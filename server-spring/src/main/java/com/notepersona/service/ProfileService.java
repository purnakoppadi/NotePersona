package com.notepersona.service;

import com.notepersona.config.NoteConstants;
import com.notepersona.dto.CloneStyleRequest;
import com.notepersona.dto.CloneStyleResponse;
import com.notepersona.dto.ProfileResponse;
import com.notepersona.dto.UpdateProfileRequest;
import com.notepersona.entity.StyleProfile;
import com.notepersona.entity.User;
import com.notepersona.exception.BadRequestException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final StyleProfileRepository styleProfileRepository;
    private final GeminiService geminiService;

    public ProfileService(
            UserRepository userRepository,
            StyleProfileRepository styleProfileRepository,
            GeminiService geminiService
    ) {
        this.userRepository = userRepository;
        this.styleProfileRepository = styleProfileRepository;
        this.geminiService = geminiService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Map<String, String> subjectMap = buildSubjectMap(styleProfileRepository.findAllByUserId(userId));
        return new ProfileResponse(ProfileResponse.ProfileUserDto.from(user), subjectMap);
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new BadRequestException("Name cannot be blank.");
            }
            user.setName(request.name().trim());
        }

        if (request.codingLanguage() != null) {
            user.setCodingLanguage(NoteConstants.validateLanguageOrDefault(request.codingLanguage(), user.getCodingLanguage()));
        }

        if (request.defaultStyle() != null) {
            user.setDefaultStyle(NoteConstants.validateStyleOrDefault(request.defaultStyle(), user.getDefaultStyle()));
        }

        userRepository.save(user);

        if (request.styleProfiles() != null) {
            for (Map.Entry<String, String> entry : request.styleProfiles().entrySet()) {
                String subject = NoteConstants.validateSubject(entry.getKey());
                String instructions = entry.getValue() == null ? "" : entry.getValue().trim();
                if (instructions.length() > 2000) {
                    throw new BadRequestException("Custom instructions for " + subject + " exceed 2,000 characters.");
                }

                StyleProfile profile = styleProfileRepository
                        .findByUserIdAndSubject(userId, subject)
                        .orElseGet(() -> {
                            StyleProfile created = new StyleProfile();
                            created.setUser(user);
                            created.setSubject(subject);
                            return created;
                        });
                profile.setCustomInstructions(instructions);
                styleProfileRepository.save(profile);
            }
        }

        Map<String, String> subjectMap = buildSubjectMap(styleProfileRepository.findAllByUserId(userId));
        return new ProfileResponse(ProfileResponse.ProfileUserDto.from(user), subjectMap);
    }

    public CloneStyleResponse cloneStyle(CloneStyleRequest request) {
        String subject = NoteConstants.validateSubject(request.subject());
        GeminiService.StyleCloneResult result =
                geminiService.cloneStyleFromSample(subject, request.sampleNote().trim());
        return new CloneStyleResponse(true, subject, result.model(), result.customInstructions());
    }

    private Map<String, String> buildSubjectMap(List<StyleProfile> rows) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String subject : NoteConstants.SUBJECTS) {
            map.put(subject, "");
        }
        for (StyleProfile row : rows) {
            if (NoteConstants.SUBJECTS.contains(row.getSubject())) {
                map.put(row.getSubject(), row.getCustomInstructions() != null ? row.getCustomInstructions() : "");
            }
        }
        return map;
    }
}

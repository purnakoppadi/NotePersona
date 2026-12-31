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

import java.util.Optional;
import java.util.UUID;

/** Reads and updates the user profile and the custom instructions. */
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
        return toResponse(findUser(userId));
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);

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

        if (request.customInstructions() != null) {
            StyleProfile profile = findStyleProfile(userId).orElseGet(StyleProfile::new);
            profile.setUser(user);
            profile.setCustomInstructions(request.customInstructions().trim());
            styleProfileRepository.save(profile);
        }

        return toResponse(user);
    }

    public CloneStyleResponse cloneStyle(CloneStyleRequest request) {
        GeminiService.StyleCloneResult result = geminiService.cloneStyleFromSample(request.sampleNote().trim());
        return new CloneStyleResponse(true, result.model(), result.customInstructions());
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Optional<StyleProfile> findStyleProfile(UUID userId) {
        return styleProfileRepository.findByUserIdAndSubject(userId, NoteConstants.SUBJECT);
    }

    private ProfileResponse toResponse(User user) {
        String customInstructions = findStyleProfile(user.getId())
                .map(StyleProfile::getCustomInstructions)
                .orElse("");
        return new ProfileResponse(ProfileResponse.ProfileUserDto.from(user), customInstructions);
    }
}

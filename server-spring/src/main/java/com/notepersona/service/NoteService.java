package com.notepersona.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.NoteConstants;
import com.notepersona.dto.GenerateNoteRequest;
import com.notepersona.dto.GenerateNoteResponse;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.dto.NoteRecordDto;
import com.notepersona.dto.NotesListResponse;
import com.notepersona.dto.RegenerateNoteRequest;
import com.notepersona.dto.RegenerateNoteResponse;
import com.notepersona.dto.RevisionDeckResponse;
import com.notepersona.dto.SaveNoteRequest;
import com.notepersona.entity.Note;
import com.notepersona.entity.StyleProfile;
import com.notepersona.entity.User;
import com.notepersona.exception.BadRequestException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

@Service
public class NoteService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/webp"
    );
    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final StyleProfileRepository styleProfileRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public NoteService(
            NoteRepository noteRepository,
            UserRepository userRepository,
            StyleProfileRepository styleProfileRepository,
            GeminiService geminiService,
            ObjectMapper objectMapper
    ) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.styleProfileRepository = styleProfileRepository;
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public GenerateNoteResponse generateNote(UUID userId, GenerateNoteRequest request) {
        String subject = NoteConstants.validateSubject(request.subject());
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        String defaultStyle = user != null ? user.getDefaultStyle() : "cheat_sheet";
        String defaultLang = user != null ? user.getCodingLanguage() : "Java";

        String style = NoteConstants.validateStyleOrDefault(request.style(), defaultStyle);
        String codingLanguage = resolveCodingLanguage(subject, request.codingLanguage(), defaultLang);
        String customInstructions = resolveCustomInstructions(userId, subject, request.customInstructions());

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                request.rawInput().trim(),
                subject,
                style,
                codingLanguage,
                request.topic(),
                customInstructions,
                null,
                null
        );

        return new GenerateNoteResponse(
                true,
                new GenerateNoteResponse.Meta(
                        subject,
                        style,
                        codingLanguage,
                        result.model(),
                        false,
                        Instant.now()
                ),
                result.note()
        );
    }

    @Transactional(readOnly = true)
    public GenerateNoteResponse generateNoteFromMedia(
            UUID userId,
            MultipartFile image,
            String rawInput,
            String subject,
            String style,
            String codingLanguage,
            String topic,
            String customInstructions
    ) {
        boolean hasImage = image != null && !image.isEmpty();
        String trimmedInput = rawInput == null ? "" : rawInput.trim();

        if (!hasImage && trimmedInput.isEmpty()) {
            throw new BadRequestException("Please provide either an image file or raw_input text.");
        }

        if (trimmedInput.length() > 25_000) {
            throw new BadRequestException("raw_input exceeds 25,000 characters.");
        }

        String validSubject = NoteConstants.validateSubject(subject);
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        String defaultStyle = user != null ? user.getDefaultStyle() : "cheat_sheet";
        String defaultLang = user != null ? user.getCodingLanguage() : "Java";

        String validStyle = NoteConstants.validateStyleOrDefault(style, defaultStyle);
        String validLanguage = resolveCodingLanguage(validSubject, codingLanguage, defaultLang);
        String resolvedCustom = resolveCustomInstructions(userId, validSubject, customInstructions);

        byte[] imageBytes = null;
        String mimeType = null;
        if (hasImage) {
            mimeType = image.getContentType();
            if (mimeType == null || !ALLOWED_IMAGE_TYPES.contains(mimeType)) {
                throw new BadRequestException("Unsupported image type. Allowed formats: PNG, JPEG, WEBP.");
            }
            if (image.getSize() > MAX_IMAGE_BYTES) {
                throw new BadRequestException("Uploaded image exceeds the 5MB size limit.");
            }
            try {
                imageBytes = image.getBytes();
            } catch (IOException ex) {
                throw new BadRequestException("Unable to read uploaded image.");
            }
        }

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                trimmedInput,
                validSubject,
                validStyle,
                validLanguage,
                topic,
                resolvedCustom,
                imageBytes,
                mimeType
        );

        return new GenerateNoteResponse(
                true,
                new GenerateNoteResponse.Meta(
                        validSubject,
                        validStyle,
                        validLanguage,
                        result.model(),
                        hasImage,
                        Instant.now()
                ),
                result.note()
        );
    }

    @Transactional
    public NoteRecordDto saveNote(UUID userId, SaveNoteRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String subject = NoteConstants.validateSubject(request.subject());
        String style = NoteConstants.validateStyleOrDefault(request.style(), user.getDefaultStyle());
        String codingLanguage = resolveCodingLanguage(subject, request.codingLanguage(), user.getCodingLanguage());
        List<String> normalizedTags = normalizeTags(request.tags());

        Note note = new Note();
        note.setUser(user);
        note.setSubject(subject);
        note.setStyle(style);
        note.setCodingLanguage(codingLanguage);
        note.setTitle(request.title().trim());
        note.setRawInput(request.rawInput().trim());
        note.setGeneratedJson(writeJson(request.generatedJson()));
        note.setTags(writeJson(normalizedTags));

        Note saved = noteRepository.save(note);
        return toRecordDto(saved);
    }

    @Transactional(readOnly = true)
    public NotesListResponse listNotes(UUID userId, String subject, String tag, String search, Integer days) {
        String validSubject = resolveOptionalSubject(subject);
        Instant since = resolveSince(days);

        List<Note> baseNotes;
        if (validSubject == null && since == null) {
            baseNotes = noteRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        } else if (validSubject != null && since == null) {
            baseNotes = noteRepository.findAllByUserIdAndSubjectOrderByCreatedAtDesc(userId, validSubject);
        } else if (validSubject == null) {
            baseNotes = noteRepository.findAllByUserIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(userId, since);
        } else {
            baseNotes = noteRepository.findAllByUserIdAndSubjectAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(
                    userId,
                    validSubject,
                    since
            );
        }

        List<NoteRecordDto> mapped = baseNotes.stream().map(this::toRecordDto).toList();

        Set<String> availableTags = new TreeSet<>();
        for (NoteRecordDto dto : mapped) {
            availableTags.addAll(dto.tags());
        }

        String normalizedTag = tag == null ? "" : tag.trim().toLowerCase(Locale.ROOT);
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        List<NoteRecordDto> filtered = mapped.stream()
                .filter(dto -> normalizedTag.isEmpty() || dto.tags().stream()
                        .anyMatch(t -> t.toLowerCase(Locale.ROOT).equals(normalizedTag)))
                .filter(dto -> {
                    if (normalizedSearch.isEmpty()) return true;
                    boolean titleMatch = dto.title().toLowerCase(Locale.ROOT).contains(normalizedSearch);
                    String pattern = dto.generatedJson() != null && dto.generatedJson().patternOrTopic() != null
                            ? dto.generatedJson().patternOrTopic().toLowerCase(Locale.ROOT)
                            : "";
                    return titleMatch || pattern.contains(normalizedSearch);
                })
                .toList();

        return new NotesListResponse(filtered, List.copyOf(availableTags));
    }

    @Transactional
    public void deleteNote(UUID userId, UUID noteId) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found."));
        noteRepository.delete(note);
    }

    @Transactional
    public RegenerateNoteResponse regenerateNote(UUID userId, UUID noteId, RegenerateNoteRequest request) {
        Note existing = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found."));

        String style = NoteConstants.validateStyleOrDefault(request.style(), existing.getStyle());
        String codingLanguage = resolveCodingLanguage(
                existing.getSubject(),
                request.codingLanguage(),
                existing.getCodingLanguage()
        );

        String customInstructions = resolveCustomInstructions(userId, existing.getSubject(), request.customInstructions());

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                existing.getRawInput(),
                existing.getSubject(),
                style,
                codingLanguage,
                null,
                customInstructions,
                null,
                null
        );

        GeneratedNoteDto regenerated = result.note();
        existing.setTitle(
                regenerated.title() != null && !regenerated.title().isBlank()
                        ? regenerated.title()
                        : existing.getTitle()
        );
        existing.setStyle(style);
        existing.setCodingLanguage(codingLanguage);
        existing.setGeneratedJson(writeJson(regenerated));
        existing.setTags(writeJson(normalizeTags(regenerated.tags())));
        existing.setLastRevisedAt(Instant.now());

        Note saved = noteRepository.save(existing);
        return new RegenerateNoteResponse(true, result.model(), toRecordDto(saved));
    }

    @Transactional(readOnly = true)
    public RevisionDeckResponse getRevisionDeck(UUID userId, Integer limit, String subject, Integer days) {
        int resolvedLimit = limit == null ? 5 : limit;
        if (resolvedLimit < 1 || resolvedLimit > 50) {
            throw new BadRequestException("limit must be an integer between 1 and 50.");
        }

        String validSubject = resolveOptionalSubject(subject);
        Instant since = resolveSince(days);
        PageRequest pageRequest = PageRequest.of(0, resolvedLimit);

        List<Note> matched = (since == null)
                ? noteRepository.findRevisionDeck(userId, validSubject, pageRequest)
                : noteRepository.findRevisionDeckSince(userId, validSubject, since, pageRequest);

        List<NoteRecordDto> notes = matched.stream()
                .map(this::toRecordDto)
                .toList();

        return new RevisionDeckResponse(notes, notes.size());
    }

    @Transactional
    public NoteRecordDto markRevised(UUID userId, UUID noteId) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found."));
        note.setLastRevisedAt(Instant.now());
        Note saved = noteRepository.save(note);
        return toRecordDto(saved);
    }

    private String resolveCodingLanguage(String subject, String requestedLanguage, String fallbackLanguage) {
        if (!"DSA".equals(subject)) {
            return null;
        }
        String fallback = (fallbackLanguage == null || fallbackLanguage.isBlank()) ? "Java" : fallbackLanguage;
        return NoteConstants.validateLanguageOrDefault(requestedLanguage, fallback);
    }

    private String resolveOptionalSubject(String subject) {
        if (subject != null && !subject.isBlank() && !"All".equalsIgnoreCase(subject.trim())) {
            return NoteConstants.validateSubject(subject.trim());
        }
        return null;
    }

    private Instant resolveSince(Integer days) {
        if (days == null) {
            return null;
        }
        if (days < 1) {
            throw new BadRequestException("days must be a positive integer.");
        }
        return Instant.now().minus(days, ChronoUnit.DAYS);
    }

    private String resolveCustomInstructions(UUID userId, String subject, String requestedCustomInstructions) {
        if (requestedCustomInstructions != null) {
            return requestedCustomInstructions;
        }
        if (userId == null) {
            return "";
        }
        return styleProfileRepository
                .findByUserIdAndSubject(userId, subject)
                .map(StyleProfile::getCustomInstructions)
                .orElse("");
    }

    private NoteRecordDto toRecordDto(Note note) {
        return new NoteRecordDto(
                note.getId(),
                note.getUser().getId(),
                note.getSubject(),
                note.getStyle(),
                note.getCodingLanguage(),
                note.getTitle(),
                note.getRawInput(),
                readNoteJson(note.getGeneratedJson()),
                readTagsJson(note.getTags()),
                note.getCreatedAt(),
                note.getLastRevisedAt()
        );
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) return List.of();
        return tags.stream()
                .filter(t -> t != null && !t.isBlank())
                .map(t -> t.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to serialize JSON.", ex);
        }
    }

    private GeneratedNoteDto readNoteJson(String raw) {
        try {
            return objectMapper.readValue(raw, GeneratedNoteDto.class);
        } catch (Exception ex) {
            return new GeneratedNoteDto(
                    "Note",
                    "",
                    "",
                    "",
                    List.of(),
                    "N/A",
                    "",
                    "",
                    List.of()
            );
        }
    }

    private List<String> readTagsJson(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        try {
            return objectMapper.readValue(raw, new TypeReference<>() {
            });
        } catch (Exception ex) {
            return List.of();
        }
    }
}

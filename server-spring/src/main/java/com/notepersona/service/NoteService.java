package com.notepersona.service;

import com.notepersona.config.NoteConstants;
import com.notepersona.dto.CategoryCountDto;
import com.notepersona.dto.GenerateNoteRequest;
import com.notepersona.dto.GenerateNoteResponse;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.dto.NoteMetaResponse;
import com.notepersona.dto.NoteRecordDto;
import com.notepersona.dto.NotesListResponse;
import com.notepersona.dto.RegenerateNoteRequest;
import com.notepersona.dto.RegenerateNoteResponse;
import com.notepersona.dto.RevisionDeckResponse;
import com.notepersona.dto.SaveNoteRequest;
import com.notepersona.entity.Note;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.entity.StyleProfile;
import com.notepersona.entity.User;
import com.notepersona.enums.NoteStatus;
import com.notepersona.exception.BadRequestException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.mapper.NoteMapper;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * All note features: generate, save, list, categories, delete, regenerate and revise.
 * Every query asks only for DSA notes, so old notes of other subjects stay hidden.
 */
@Service
public class NoteService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/webp"
    );
    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;
    private static final int MAX_RAW_INPUT_LENGTH = 25_000;
    private static final int MAX_DAYS = 3650; // 10 years

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final StyleProfileRepository styleProfileRepository;
    private final SolvedProblemRepository solvedProblemRepository;
    private final GeminiService geminiService;
    private final NoteMapper noteMapper;

    public NoteService(
            NoteRepository noteRepository,
            UserRepository userRepository,
            StyleProfileRepository styleProfileRepository,
            SolvedProblemRepository solvedProblemRepository,
            GeminiService geminiService,
            NoteMapper noteMapper
    ) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.styleProfileRepository = styleProfileRepository;
        this.solvedProblemRepository = solvedProblemRepository;
        this.geminiService = geminiService;
        this.noteMapper = noteMapper;
    }

    public NoteMetaResponse getMeta() {
        List<NoteMetaResponse.StyleOption> styles = NoteConstants.STYLES.stream()
                .map(id -> new NoteMetaResponse.StyleOption(id, NoteConstants.STYLE_DESCRIPTIONS.get(id)))
                .toList();
        return new NoteMetaResponse(styles, NoteConstants.CODING_LANGUAGES);
    }

    /** Creates a note from text. The text is already checked by @Valid in the controller. */
    @Transactional(readOnly = true)
    public GenerateNoteResponse generateNote(UUID userId, GenerateNoteRequest request) {
        return askGeminiForNote(userId, request, null, null);
    }

    /** Creates a note from an image. The user can also add text, or send only text. */
    @Transactional(readOnly = true)
    public GenerateNoteResponse generateNoteFromMedia(UUID userId, GenerateNoteRequest request, MultipartFile image) {
        boolean hasImage = image != null && !image.isEmpty();
        String rawInput = trimOrEmpty(request.rawInput());

        if (!hasImage && rawInput.isEmpty()) {
            throw new BadRequestException("Please provide either an image file or raw_input text.");
        }
        if (rawInput.length() > MAX_RAW_INPUT_LENGTH) {
            throw new BadRequestException("raw_input exceeds 25,000 characters.");
        }

        if (!hasImage) {
            return askGeminiForNote(userId, request, null, null);
        }
        return askGeminiForNote(userId, request, readImage(image), image.getContentType());
    }

    /** The common code of generateNote and generateNoteFromMedia. The note is not saved here. */
    private GenerateNoteResponse askGeminiForNote(
            UUID userId,
            GenerateNoteRequest request,
            byte[] imageBytes,
            String imageMimeType
    ) {
        User user = findUser(userId);
        String rawInput = trimOrEmpty(request.rawInput());
        String style = NoteConstants.validateStyleOrDefault(request.style(), user.getDefaultStyle());
        String codingLanguage = resolveCodingLanguage(request.codingLanguage(), user.getCodingLanguage());
        String customInstructions = resolveCustomInstructions(userId, request.customInstructions());

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                rawInput, style, codingLanguage, customInstructions, imageBytes, imageMimeType);

        boolean hasImage = imageBytes != null;
        GenerateNoteResponse.Meta meta = new GenerateNoteResponse.Meta(
                style, codingLanguage, result.model(), hasImage, Instant.now());
        return new GenerateNoteResponse(true, meta, result.note());
    }

    @Transactional
    public NoteRecordDto saveNote(UUID userId, SaveNoteRequest request) {
        return noteMapper.toRecordDto(noteRepository.save(newNote(userId, request)));
    }

    /**
     * Saves the note of a solved problem and connects both. If one part fails, nothing is saved.
     * Nothing is saved either if the problem does not wait any more, for example because another server was faster.
     */
    @Transactional
    public void saveProblemNote(UUID userId, SolvedProblem problem, SaveNoteRequest request) {
        if (solvedProblemRepository.findByIdAndNoteStatus(problem.getId(), NoteStatus.PENDING).isEmpty()) {
            return;
        }
        Note note = newNote(userId, request);
        note.setPlatform(problem.getPlatform());
        note.setProblemUrl(problem.getUrl());
        note.setDifficulty(problem.getDifficulty());
        note.setSolvedAt(problem.getSolvedAt());
        noteRepository.save(note);

        problem.setNoteId(note.getId());
        problem.setNoteStatus(NoteStatus.READY);
        problem.setError(null);
        solvedProblemRepository.save(problem);
    }

    private Note newNote(UUID userId, SaveNoteRequest request) {
        User user = findUser(userId);
        GeneratedNoteDto content = request.generatedJson();
        if (!content.hasRequiredCode()) {
            throw new BadRequestException("generated_json must have code for brute_force and optimal.");
        }

        Note note = new Note();
        note.setUser(user);
        note.setCategory(NoteConstants.categoryOrOthers(content.category()));
        note.setStyle(NoteConstants.validateStyleOrDefault(request.style(), user.getDefaultStyle()));
        note.setCodingLanguage(resolveCodingLanguage(request.codingLanguage(), user.getCodingLanguage()));
        note.setTitle(request.title().trim());
        note.setRawInput(request.rawInput().trim());
        note.setGeneratedJson(noteMapper.toJson(content));
        note.setTags(noteMapper.toJson(normalizeTags(request.tags())));
        return note;
    }

    /** All filters are optional and work together. The available tags are the tags inside the category. */
    @Transactional(readOnly = true)
    public NotesListResponse listNotes(UUID userId, String category, String tag, String search, Integer days) {
        List<NoteRecordDto> matchingNotes = new ArrayList<>();
        Set<String> availableTags = new TreeSet<>();

        for (NoteRecordDto note : loadNotes(userId, days)) {
            if (matchesCategory(note, category)) {
                availableTags.addAll(note.tags());
                if (matchesTag(note, tag) && matchesSearch(note, search)) {
                    matchingNotes.add(note);
                }
            }
        }
        return new NotesListResponse(matchingNotes, new ArrayList<>(availableTags));
    }

    /** Counts the notes of each category. Empty categories are left out, and the biggest one comes first. */
    @Transactional(readOnly = true)
    public List<CategoryCountDto> countCategories(UUID userId, Integer days) {
        return countCategories(loadNotes(userId, days));
    }

    /** The same for notes that are already loaded. */
    public List<CategoryCountDto> countCategories(List<NoteRecordDto> notes) {
        List<CategoryCountDto> counts = new ArrayList<>();

        for (String category : NoteConstants.CATEGORIES) {
            int count = 0;
            for (NoteRecordDto note : notes) {
                if (matchesCategory(note, category)) {
                    count++;
                }
            }
            if (count > 0) {
                counts.add(new CategoryCountDto(category, count));
            }
        }
        counts.sort((first, second) -> second.count() - first.count());
        return counts;
    }

    /** Loads the notes of one user. With days, only the notes that were solved or saved in the last days. */
    public List<NoteRecordDto> loadNotes(UUID userId, Integer days) {
        Instant since = resolveSince(days);

        List<Note> notes = (since == null)
                ? noteRepository.findAllByUserIdAndSubjectOrderByCreatedAtDesc(userId, NoteConstants.SUBJECT)
                : noteRepository.findAllSince(userId, NoteConstants.SUBJECT, since);

        return notes.stream().map(noteMapper::toRecordDto).toList();
    }

    /** True if no category is selected, or if the note is in the selected category. */
    private boolean matchesCategory(NoteRecordDto note, String category) {
        return category == null || category.isBlank() || note.category().equals(category);
    }

    /** True if no tag is selected, or if the note has the selected tag. */
    private boolean matchesTag(NoteRecordDto note, String tag) {
        if (tag == null || tag.isBlank()) {
            return true;
        }
        for (String noteTag : note.tags()) {
            if (noteTag.equalsIgnoreCase(tag.trim())) {
                return true;
            }
        }
        return false;
    }

    /** True if there is no search text, or if the title or the pattern contains it. */
    private boolean matchesSearch(NoteRecordDto note, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String searchText = search.trim().toLowerCase(Locale.ROOT);
        String title = note.title().toLowerCase(Locale.ROOT);

        String pattern = "";
        if (note.generatedJson() != null && note.generatedJson().patternOrTopic() != null) {
            pattern = note.generatedJson().patternOrTopic().toLowerCase(Locale.ROOT);
        }
        return title.contains(searchText) || pattern.contains(searchText);
    }

    @Transactional
    public NoteRecordDto changeCategory(UUID userId, UUID noteId, String category) {
        Note note = findNote(userId, noteId);
        note.setCategory(NoteConstants.validateCategory(category));
        return noteMapper.toRecordDto(noteRepository.save(note));
    }

    @Transactional
    public void deleteNote(UUID userId, UUID noteId) {
        noteRepository.delete(findNote(userId, noteId));

        // The solved problem stays in the list, and the user can create a new note for it
        SolvedProblem problem = solvedProblemRepository.findByUserIdAndNoteId(userId, noteId).orElse(null);
        if (problem != null) {
            problem.setNoteId(null);
            problem.setNoteStatus(NoteStatus.NOT_REQUESTED);
            solvedProblemRepository.save(problem);
        }
    }

    @Transactional
    public RegenerateNoteResponse regenerateNote(UUID userId, UUID noteId, RegenerateNoteRequest request) {
        Note note = findNote(userId, noteId);
        String style = NoteConstants.validateStyleOrDefault(request.style(), note.getStyle());
        String codingLanguage = resolveCodingLanguage(request.codingLanguage(), note.getCodingLanguage());
        String customInstructions = resolveCustomInstructions(userId, request.customInstructions());

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                note.getRawInput(), style, codingLanguage, customInstructions, null, null);
        GeneratedNoteDto newContent = result.note();

        if (newContent.title() != null && !newContent.title().isBlank()) {
            note.setTitle(newContent.title());
        }
        note.setCategory(newContent.category());
        note.setStyle(style);
        note.setCodingLanguage(codingLanguage);
        note.setGeneratedJson(noteMapper.toJson(newContent));
        note.setTags(noteMapper.toJson(normalizeTags(newContent.tags())));
        note.setLastRevisedAt(Instant.now());

        Note saved = noteRepository.save(note);
        return new RegenerateNoteResponse(true, result.model(), noteMapper.toRecordDto(saved));
    }

    @Transactional(readOnly = true)
    public RevisionDeckResponse getRevisionDeck(UUID userId, Integer limit, String category, Integer days) {
        int resolvedLimit = limit == null ? 5 : limit;
        if (resolvedLimit < 1 || resolvedLimit > 50) {
            throw new BadRequestException("limit must be an integer between 1 and 50.");
        }

        Instant since = resolveSince(days);
        // Old notes have no category in the database, so with a category we load all notes and filter below
        boolean hasCategory = category != null && !category.isBlank();
        Pageable page = hasCategory ? Pageable.unpaged() : PageRequest.of(0, resolvedLimit);

        List<Note> matched = (since == null)
                ? noteRepository.findRevisionDeck(userId, NoteConstants.SUBJECT, page)
                : noteRepository.findRevisionDeckSince(userId, NoteConstants.SUBJECT, since, page);

        List<NoteRecordDto> deck = new ArrayList<>();
        for (Note note : matched) {
            NoteRecordDto dto = noteMapper.toRecordDto(note);
            if (deck.size() < resolvedLimit && matchesCategory(dto, category)) {
                deck.add(dto);
            }
        }
        return new RevisionDeckResponse(deck, deck.size());
    }

    @Transactional
    public NoteRecordDto markRevised(UUID userId, UUID noteId) {
        Note note = findNote(userId, noteId);
        note.setLastRevisedAt(Instant.now());
        return noteMapper.toRecordDto(noteRepository.save(note));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Note findNote(UUID userId, UUID noteId) {
        return noteRepository.findByIdAndUserIdAndSubject(noteId, userId, NoteConstants.SUBJECT)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found."));
    }

    private byte[] readImage(MultipartFile image) {
        String mimeType = image.getContentType();
        if (mimeType == null || !ALLOWED_IMAGE_TYPES.contains(mimeType)) {
            throw new BadRequestException("Unsupported image type. Allowed formats: PNG, JPEG, WEBP.");
        }
        if (image.getSize() > MAX_IMAGE_BYTES) {
            throw new BadRequestException("Uploaded image exceeds the 5MB size limit.");
        }
        try {
            return image.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded image.");
        }
    }

    private String resolveCodingLanguage(String requestedLanguage, String fallbackLanguage) {
        String fallback = (fallbackLanguage == null || fallbackLanguage.isBlank()) ? "Java" : fallbackLanguage;
        return NoteConstants.validateLanguageOrDefault(requestedLanguage, fallback);
    }

    private Instant resolveSince(Integer days) {
        if (days == null) {
            return null;
        }
        if (days < 1 || days > MAX_DAYS) {
            throw new BadRequestException("days must be between 1 and " + MAX_DAYS + ".");
        }
        return Instant.now().minus(days, ChronoUnit.DAYS);
    }

    private String resolveCustomInstructions(UUID userId, String requestedCustomInstructions) {
        if (requestedCustomInstructions != null) {
            return requestedCustomInstructions;
        }
        return styleProfileRepository
                .findByUserIdAndSubject(userId, NoteConstants.SUBJECT)
                .map(StyleProfile::getCustomInstructions)
                .orElse("");
    }

    private String trimOrEmpty(String text) {
        return (text == null) ? "" : text.trim();
    }

    /** Makes tags lowercase and removes empty and repeated ones. */
    private List<String> normalizeTags(List<String> tags) {
        List<String> cleanTags = new ArrayList<>();
        if (tags == null) {
            return cleanTags;
        }
        for (String tag : tags) {
            String cleanTag = trimOrEmpty(tag).toLowerCase(Locale.ROOT);
            if (!cleanTag.isEmpty() && !cleanTags.contains(cleanTag)) {
                cleanTags.add(cleanTag);
            }
        }
        return cleanTags;
    }
}

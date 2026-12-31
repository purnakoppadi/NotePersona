package com.notepersona.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.NoteConstants;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.dto.NoteRecordDto;
import com.notepersona.entity.Note;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Turns a Note entity into a DTO, and reads or writes its JSON columns.
 * It also finds a category for old notes that have none.
 */
@Component
public class NoteMapper {

    private final ObjectMapper objectMapper;

    public NoteMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public NoteRecordDto toRecordDto(Note note) {
        GeneratedNoteDto content = readNoteJson(note.getGeneratedJson());
        List<String> tags = readTagsJson(note.getTags());

        String category = note.getCategory();
        if (category == null) {
            category = findCategory(content.patternOrTopic(), tags);
        }

        return new NoteRecordDto(
                note.getId(),
                note.getUser().getId(),
                category,
                note.getStyle(),
                note.getCodingLanguage(),
                note.getTitle(),
                note.getRawInput(),
                content,
                tags,
                note.getCreatedAt(),
                note.getLastRevisedAt(),
                note.getPlatform(),
                note.getProblemUrl(),
                note.getDifficulty(),
                note.getSolvedAt()
        );
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to serialize JSON.", ex);
        }
    }

    /** Looks for known words, first in the pattern and then in the tags. */
    private String findCategory(String pattern, List<String> tags) {
        String patternWords = toWords(pattern);
        String tagWords = toWords(String.join(" ", tags));

        for (String text : List.of(patternWords, tagWords)) {
            for (String[] row : NoteConstants.CATEGORY_WORDS) {
                if (text.contains(" " + row[0])) {
                    return row[1];
                }
            }
        }
        return NoteConstants.OTHERS;
    }

    /** Turns "Two-Pointers / DP" into " two pointers dp", so there is a space before every word. */
    private String toWords(String text) {
        if (text == null) {
            return "";
        }
        return " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ");
    }

    /** If the saved JSON is broken, the user still sees an empty note and not an error. */
    private GeneratedNoteDto readNoteJson(String raw) {
        try {
            return objectMapper.readValue(raw, GeneratedNoteDto.class);
        } catch (Exception ex) {
            return objectMapper.convertValue(Map.of("title", "Note"), GeneratedNoteDto.class);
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

package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.enums.Platform;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** One saved note, as we send it to the frontend. */
public record NoteRecordDto(
    UUID id,
    @JsonProperty("user_id")
    UUID userId,
    String category,
    String style,
    @JsonProperty("coding_language")
    String codingLanguage,
    String title,
    @JsonProperty("raw_input")
    String rawInput,
    @JsonProperty("generated_json")
    GeneratedNoteDto generatedJson,
    List<String> tags,
    @JsonProperty("created_at")
    Instant createdAt,
    @JsonProperty("last_revised_at")
    Instant lastRevisedAt,

    // Only for notes that were created from a solved problem
    Platform platform,
    @JsonProperty("problem_url")
    String problemUrl,
    String difficulty,
    @JsonProperty("solved_at")
    Instant solvedAt
) {
}

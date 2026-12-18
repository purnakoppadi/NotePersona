package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record NoteRecordDto(
    UUID id,
    @JsonProperty("user_id")
    UUID userId,
    String subject,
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
    Instant lastRevisedAt
) {
}

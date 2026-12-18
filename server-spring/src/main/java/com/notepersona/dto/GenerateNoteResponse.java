package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record GenerateNoteResponse(
    boolean success,
    Meta meta,
    GeneratedNoteDto note
) {
    public record Meta(
        String subject,
        String style,
        @JsonProperty("coding_language")
        String codingLanguage,
        String model,
        @JsonProperty("media_attached")
        boolean mediaAttached,
        @JsonProperty("generated_at")
        Instant generatedAt
    ) {
    }
}

package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** Response with a new generated note. The note is not saved yet. */
public record GenerateNoteResponse(
    boolean success,
    Meta meta,
    GeneratedNoteDto note
) {
    /** How the note was made: the options and the Gemini model. */
    public record Meta(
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

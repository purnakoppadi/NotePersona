package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Response with the styles and coding languages that the user can choose. */
public record NoteMetaResponse(
    List<StyleOption> styles,
    @JsonProperty("coding_languages")
    List<String> codingLanguages
) {
    /** One learning style and what it means. */
    public record StyleOption(String id, String description) {
    }
}

package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegenerateNoteRequest(
    @NotBlank(message = "style is required.")
    String style,

    @JsonProperty("coding_language")
    String codingLanguage,

    @Size(max = 2000, message = "custom_instructions exceeds 2,000 characters.")
    @JsonProperty("custom_instructions")
    String customInstructions
) {
}

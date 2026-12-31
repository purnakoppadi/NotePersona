package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Response with the style rules that Gemini found in the sample note. */
public record CloneStyleResponse(
    boolean success,
    String model,
    @JsonProperty("custom_instructions")
    String customInstructions
) {
}

package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateNoteRequest(
    @NotBlank(message = "raw_input is required and cannot be empty.")
    @Size(max = 25000, message = "raw_input exceeds 25,000 characters.")
    @JsonProperty("raw_input")
    String rawInput,

    @NotBlank(message = "subject is required.")
    String subject,

    String style,

    @JsonProperty("coding_language")
    String codingLanguage,

    @Size(max = 120, message = "topic exceeds 120 characters.")
    String topic,

    @Size(max = 2000, message = "custom_instructions exceeds 2,000 characters.")
    @JsonProperty("custom_instructions")
    String customInstructions
) {
}

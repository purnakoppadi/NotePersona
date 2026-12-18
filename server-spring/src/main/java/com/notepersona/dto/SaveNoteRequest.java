package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SaveNoteRequest(
    @NotBlank(message = "subject is required.")
    String subject,

    String style,

    @JsonProperty("coding_language")
    String codingLanguage,

    @NotBlank(message = "title is required.")
    @Size(max = 255, message = "title must be 255 characters or fewer.")
    String title,

    @NotBlank(message = "raw_input is required.")
    @JsonProperty("raw_input")
    String rawInput,

    @NotNull(message = "generated_json is required.")
    @JsonProperty("generated_json")
    GeneratedNoteDto generatedJson,

    List<String> tags
) {
}

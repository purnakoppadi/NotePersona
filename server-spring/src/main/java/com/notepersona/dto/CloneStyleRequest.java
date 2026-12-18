package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CloneStyleRequest(
    @NotBlank(message = "subject is required.")
    String subject,

    @NotBlank(message = "sample_note is required and cannot be empty.")
    @Size(max = 15000, message = "sample_note exceeds 15,000 characters.")
    @JsonProperty("sample_note")
    String sampleNote
) {
}

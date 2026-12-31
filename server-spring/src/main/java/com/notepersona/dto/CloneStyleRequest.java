package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request to copy a writing style: it holds one sample note from the user. */
public record CloneStyleRequest(
    @NotBlank(message = "sample_note is required and cannot be empty.")
    @Size(max = 15000, message = "sample_note exceeds 15,000 characters.")
    @JsonProperty("sample_note")
    String sampleNote
) {
}

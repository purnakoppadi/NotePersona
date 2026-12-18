package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CloneStyleResponse(
    boolean success,
    String subject,
    String model,
    @JsonProperty("custom_instructions")
    String customInstructions
) {
}

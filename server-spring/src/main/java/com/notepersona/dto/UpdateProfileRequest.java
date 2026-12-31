package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

/** Request to update the profile. Fields that are null are not changed. */
public record UpdateProfileRequest(
    @Size(max = 120, message = "Name must be 120 characters or fewer.")
    String name,

    @JsonProperty("coding_language")
    String codingLanguage,

    @JsonProperty("default_style")
    String defaultStyle,

    @Size(max = 2000, message = "custom_instructions exceeds 2,000 characters.")
    @JsonProperty("custom_instructions")
    String customInstructions
) {
}

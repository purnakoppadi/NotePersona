package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record UpdateProfileRequest(
    @Size(max = 120, message = "Name must be 120 characters or fewer.")
    String name,

    @JsonProperty("coding_language")
    String codingLanguage,

    @JsonProperty("default_style")
    String defaultStyle,

    @JsonProperty("style_profiles")
    Map<String, String> styleProfiles
) {
}

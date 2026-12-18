package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.entity.User;

import java.util.Map;
import java.util.UUID;

public record ProfileResponse(
    ProfileUserDto user,
    @JsonProperty("style_profiles")
    Map<String, String> styleProfiles
) {
    public record ProfileUserDto(
        UUID id,
        String name,
        String email,
        @JsonProperty("coding_language")
        String codingLanguage,
        @JsonProperty("default_style")
        String defaultStyle
    ) {
        public static ProfileUserDto from(User user) {
            return new ProfileUserDto(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getCodingLanguage(),
                    user.getDefaultStyle()
            );
        }
    }
}

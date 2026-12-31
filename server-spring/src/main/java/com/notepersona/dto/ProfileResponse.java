package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.entity.User;

import java.util.UUID;

/** Response with the user details and the custom instructions. */
public record ProfileResponse(
    ProfileUserDto user,
    @JsonProperty("custom_instructions")
    String customInstructions
) {
    /** The user details that the profile page shows. */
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

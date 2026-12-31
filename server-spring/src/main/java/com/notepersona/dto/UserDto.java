package com.notepersona.dto;

import com.notepersona.entity.User;

import java.util.UUID;

/** The logged-in user, as we send it to the frontend. It never has the password. */
public record UserDto(
    UUID id,
    String name,
    String email,
    String codingLanguage,
    String defaultStyle
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCodingLanguage(),
                user.getDefaultStyle()
        );
    }
}

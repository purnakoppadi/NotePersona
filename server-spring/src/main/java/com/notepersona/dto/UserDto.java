package com.notepersona.dto;

import com.notepersona.entity.User;

import java.util.UUID;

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

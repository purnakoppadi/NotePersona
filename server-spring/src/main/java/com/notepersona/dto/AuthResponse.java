package com.notepersona.dto;

/** Response after register or login: the JWT token and the user. */
public record AuthResponse(String token, UserDto user) {
}

package com.notepersona.security;

import java.util.UUID;

/** The logged-in user, read from the JWT token. */
public record UserPrincipal(UUID userId, String email, String name) {
}

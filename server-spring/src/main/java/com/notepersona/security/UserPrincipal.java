package com.notepersona.security;

import java.util.UUID;

public record UserPrincipal(UUID userId, String email, String name) {
}

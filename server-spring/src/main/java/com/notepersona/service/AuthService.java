package com.notepersona.service;

import com.notepersona.dto.AuthResponse;
import com.notepersona.dto.LoginRequest;
import com.notepersona.dto.RegisterRequest;
import com.notepersona.dto.UserDto;
import com.notepersona.entity.StyleProfile;
import com.notepersona.entity.User;
import com.notepersona.exception.BadRequestException;
import com.notepersona.exception.ConflictException;
import com.notepersona.exception.UnauthorizedException;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/** Creates accounts, checks logins and finds the current user. */
@Service
public class AuthService {

    /** BCrypt, which hashes the passwords, cannot use more. One letter can need up to 4 bytes. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final StyleProfileRepository styleProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            StyleProfileRepository styleProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.styleProfileRepository = styleProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new BadRequestException("This password is too long. Please use a shorter one.");
        }
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setCodingLanguage("Java");
        user.setDefaultStyle("cheat_sheet");

        User savedUser = userRepository.save(user);

        StyleProfile profile = new StyleProfile();
        profile.setUser(savedUser);
        styleProfileRepository.save(profile);

        String token = jwtService.generateToken(savedUser);
        return new AuthResponse(token, UserDto.from(savedUser));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User session is no longer valid."));
        return UserDto.from(user);
    }
}

package com.notepersona.repository;

import com.notepersona.entity.StyleProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Reads and saves rows of the style_profiles table. */
public interface StyleProfileRepository extends JpaRepository<StyleProfile, UUID> {
    Optional<StyleProfile> findByUserIdAndSubject(UUID userId, String subject);
}

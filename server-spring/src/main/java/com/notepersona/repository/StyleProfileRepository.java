package com.notepersona.repository;

import com.notepersona.entity.StyleProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StyleProfileRepository extends JpaRepository<StyleProfile, UUID> {
    List<StyleProfile> findAllByUserId(UUID userId);
    Optional<StyleProfile> findByUserIdAndSubject(UUID userId, String subject);
}

package com.notepersona.repository;

import com.notepersona.entity.Note;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    List<Note> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Note> findAllByUserIdAndSubjectOrderByCreatedAtDesc(UUID userId, String subject);

    List<Note> findAllByUserIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(UUID userId, Instant since);

    List<Note> findAllByUserIdAndSubjectAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(
        UUID userId,
        String subject,
        Instant since
    );

    Optional<Note> findByIdAndUserId(UUID id, UUID userId);

    @Query("""
        SELECT n FROM Note n
        WHERE n.user.id = :userId
          AND (:subject IS NULL OR n.subject = :subject)
        ORDER BY CASE WHEN n.lastRevisedAt IS NULL THEN 0 ELSE 1 END ASC,
                 n.lastRevisedAt ASC,
                 n.createdAt ASC
        """)
    List<Note> findRevisionDeck(
        @Param("userId") UUID userId,
        @Param("subject") String subject,
        Pageable pageable
    );

    @Query("""
        SELECT n FROM Note n
        WHERE n.user.id = :userId
          AND (:subject IS NULL OR n.subject = :subject)
          AND n.createdAt >= :since
        ORDER BY CASE WHEN n.lastRevisedAt IS NULL THEN 0 ELSE 1 END ASC,
                 n.lastRevisedAt ASC,
                 n.createdAt ASC
        """)
    List<Note> findRevisionDeckSince(
        @Param("userId") UUID userId,
        @Param("subject") String subject,
        @Param("since") Instant since,
        Pageable pageable
    );
}

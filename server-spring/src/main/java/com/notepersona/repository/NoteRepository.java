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

/**
 * Reads and saves rows of the notes table.
 * Every query filters by subject, so old notes that are not DSA stay hidden but are not deleted.
 */
public interface NoteRepository extends JpaRepository<Note, UUID> {

    List<Note> findAllByUserIdAndSubjectOrderByCreatedAtDesc(UUID userId, String subject);

    /** The date of a note is the day the problem was solved, or the day the note was saved. */
    @Query("""
        SELECT n FROM Note n
        WHERE n.user.id = :userId
          AND n.subject = :subject
          AND COALESCE(n.solvedAt, n.createdAt) >= :since
        ORDER BY n.createdAt DESC
        """)
    List<Note> findAllSince(
        @Param("userId") UUID userId,
        @Param("subject") String subject,
        @Param("since") Instant since
    );

    Optional<Note> findByIdAndUserIdAndSubject(UUID id, UUID userId, String subject);

    @Query("""
        SELECT n FROM Note n
        WHERE n.user.id = :userId
          AND n.subject = :subject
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
          AND n.subject = :subject
          AND COALESCE(n.solvedAt, n.createdAt) >= :since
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

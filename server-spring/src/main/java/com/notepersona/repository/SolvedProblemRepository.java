package com.notepersona.repository;

import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Reads and saves rows of the solved_problems table. */
public interface SolvedProblemRepository extends JpaRepository<SolvedProblem, UUID> {

    /** Newest first. Problems of a removed platform, or from before it was connected, are not shown. */
    @Query("""
        SELECT p FROM SolvedProblem p
        JOIN PlatformAccount a ON a.user = p.user AND a.platform = p.platform
        WHERE p.user.id = :userId
          AND p.solvedAt >= a.trackFrom
          AND p.solvedAt >= :since
        ORDER BY p.solvedAt DESC
        """)
    List<SolvedProblem> findAllSince(@Param("userId") UUID userId, @Param("since") Instant since);

    List<SolvedProblem> findAllByUserIdAndNoteStatusOrderBySolvedAtDesc(UUID userId, NoteStatus noteStatus);

    Optional<SolvedProblem> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Finds the problem if it still waits for a note, and locks its row until the end of the transaction.
     * A second server has to wait, and then it finds nothing. So two servers never save the same note.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SolvedProblem> findByIdAndNoteStatus(UUID id, NoteStatus noteStatus);

    Optional<SolvedProblem> findByUserIdAndNoteId(UUID userId, UUID noteId);

    @Query("SELECT p.slug FROM SolvedProblem p WHERE p.user.id = :userId AND p.platform = :platform")
    List<String> findSlugs(@Param("userId") UUID userId, @Param("platform") Platform platform);

    /** Deletes the problems that were solved before this time. Problems with a note stay. */
    @Transactional
    @Modifying
    @Query("""
        DELETE FROM SolvedProblem p
        WHERE p.user.id = :userId
          AND p.platform = :platform
          AND p.noteStatus <> com.notepersona.enums.NoteStatus.READY
          AND p.solvedAt < :before
        """)
    void deleteProblemsWithoutNote(
        @Param("userId") UUID userId,
        @Param("platform") Platform platform,
        @Param("before") Instant before
    );
}

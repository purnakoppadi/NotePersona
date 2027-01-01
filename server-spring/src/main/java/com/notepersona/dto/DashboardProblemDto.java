package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;

import java.time.Instant;
import java.util.UUID;

/** One of the latest solved problems on the Dashboard. The category is null if there is no note. */
public record DashboardProblemDto(
    UUID id,
    String title,
    String url,
    Platform platform,
    @JsonProperty("platform_name")
    String platformName,
    String difficulty,
    String category,
    @JsonProperty("solved_at")
    Instant solvedAt,
    @JsonProperty("note_status")
    NoteStatus noteStatus,
    @JsonProperty("note_id")
    UUID noteId
) {
}

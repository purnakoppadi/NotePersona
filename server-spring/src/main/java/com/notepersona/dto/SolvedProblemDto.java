package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.enums.SolvedDay;

import java.time.Instant;
import java.util.UUID;

/** One solved problem with its note status, as we send it to the frontend. */
public record SolvedProblemDto(
    UUID id,
    Platform platform,
    @JsonProperty("platform_name")
    String platformName,
    String title,
    String url,
    String difficulty,
    String topics,
    @JsonProperty("solved_at")
    Instant solvedAt,
    SolvedDay day,
    @JsonProperty("note_status")
    NoteStatus noteStatus,
    @JsonProperty("note_id")
    UUID noteId,
    String error
) {
}

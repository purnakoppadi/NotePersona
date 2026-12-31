package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

/** Response after a note is deleted. */
public record DeleteNoteResponse(
    boolean success,
    @JsonProperty("deleted_id")
    UUID deletedId
) {
}

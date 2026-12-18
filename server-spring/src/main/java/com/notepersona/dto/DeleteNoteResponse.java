package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record DeleteNoteResponse(
    boolean success,
    @JsonProperty("deleted_id")
    UUID deletedId
) {
}

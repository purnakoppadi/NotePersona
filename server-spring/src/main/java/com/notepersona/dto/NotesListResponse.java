package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Response with the saved notes of the user and all their tags. */
public record NotesListResponse(
    List<NoteRecordDto> notes,
    @JsonProperty("available_tags")
    List<String> availableTags
) {
}

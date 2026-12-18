package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record NotesListResponse(
    List<NoteRecordDto> notes,
    @JsonProperty("available_tags")
    List<String> availableTags
) {
}

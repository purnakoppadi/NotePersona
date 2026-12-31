package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Response with the notes that the user should revise now. */
public record RevisionDeckResponse(
    List<NoteRecordDto> notes,
    @JsonProperty("total_in_deck")
    int totalInDeck
) {
}

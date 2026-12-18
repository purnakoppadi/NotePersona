package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RevisionDeckResponse(
    List<NoteRecordDto> notes,
    @JsonProperty("total_in_deck")
    int totalInDeck
) {
}

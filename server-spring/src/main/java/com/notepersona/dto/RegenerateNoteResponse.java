package com.notepersona.dto;

public record RegenerateNoteResponse(
    boolean success,
    String model,
    NoteRecordDto note
) {
}

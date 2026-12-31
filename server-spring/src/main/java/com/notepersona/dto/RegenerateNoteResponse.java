package com.notepersona.dto;

/** Response after a saved note is written again by Gemini. */
public record RegenerateNoteResponse(
    boolean success,
    String model,
    NoteRecordDto note
) {
}

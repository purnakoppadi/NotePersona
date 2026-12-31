package com.notepersona.dto;

/** Response after a note is saved, marked as revised or moved to another category. */
public record NoteActionResponse(
    boolean success,
    NoteRecordDto note
) {
}

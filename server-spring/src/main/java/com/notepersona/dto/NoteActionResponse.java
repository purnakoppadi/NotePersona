package com.notepersona.dto;

public record NoteActionResponse(
    boolean success,
    NoteRecordDto note
) {
}

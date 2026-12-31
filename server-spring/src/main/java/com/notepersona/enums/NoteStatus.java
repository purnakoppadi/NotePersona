package com.notepersona.enums;

/**
 * Shows if a solved problem already has a note.
 * If you add one, also drop the "solved_problems_note_status_check" rule in the database.
 */
public enum NoteStatus {
    /** The user deleted the note. It can be created again. */
    NOT_REQUESTED,
    /** Waits until the note is written in the background. */
    PENDING,
    /** The note is saved. */
    READY,
    /** Something went wrong. The user can try again. */
    FAILED
}

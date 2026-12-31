package com.notepersona.enums;

import com.notepersona.config.IndiaTime;

import java.time.Instant;
import java.time.LocalDate;

/** The day a problem was solved, for the filter in the list of solved problems. */
public enum SolvedDay {
    TODAY, YESTERDAY, EARLIER;

    public static SolvedDay of(Instant solvedAt, LocalDate today) {
        LocalDate day = IndiaTime.toDay(solvedAt);
        if (day.isBefore(today.minusDays(1))) {
            return EARLIER;
        }
        return day.isBefore(today) ? YESTERDAY : TODAY;
    }
}

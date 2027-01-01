package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/** One Indian day on the Dashboard and how many problems were solved on it. */
public record ActivityDayDto(
    LocalDate date,
    @JsonProperty("solved_count")
    int solvedCount
) {
}

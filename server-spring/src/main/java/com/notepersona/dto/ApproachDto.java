package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** One way to solve the problem: the brute force, a better approach or the optimal solution. */
public record ApproachDto(
    String name,
    String idea,
    List<String> steps,
    String code,
    @JsonProperty("time_complexity")
    String timeComplexity,
    @JsonProperty("space_complexity")
    String spaceComplexity,
    String explanation
) {
    /** True if the approach exists and Gemini wrote code for it. */
    public static boolean hasCode(ApproachDto approach) {
        return approach != null && approach.code() != null && !approach.code().isBlank();
    }
}

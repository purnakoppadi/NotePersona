package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** All numbers and lists for the Dashboard screen. */
public record DashboardResponse(
    @JsonProperty("solved_today")
    int solvedToday,
    @JsonProperty("solved_this_week")
    int solvedThisWeek,
    @JsonProperty("total_solved")
    int totalSolved,
    @JsonProperty("total_notes")
    int totalNotes,
    @JsonProperty("not_revised")
    int notRevised,
    @JsonProperty("pending_notes")
    int pendingNotes,
    @JsonProperty("current_streak")
    int currentStreak,
    @JsonProperty("best_streak")
    int bestStreak,
    List<DashboardPlatformDto> platforms,
    List<CategoryCountDto> topics,
    List<ActivityDayDto> activity,
    @JsonProperty("recent_problems")
    List<DashboardProblemDto> recentProblems
) {
}

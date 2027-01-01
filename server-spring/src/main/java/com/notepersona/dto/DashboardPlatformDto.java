package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.enums.Platform;

import java.time.Instant;

/** One platform on the Dashboard. If it is not connected, the solved count is 0 and the rest is null. */
public record DashboardPlatformDto(
    Platform platform,
    @JsonProperty("platform_name")
    String platformName,
    boolean connected,
    String username,
    @JsonProperty("solved_count")
    int solvedCount,
    @JsonProperty("last_checked_at")
    Instant lastCheckedAt,
    @JsonProperty("last_error")
    String lastError
) {
}

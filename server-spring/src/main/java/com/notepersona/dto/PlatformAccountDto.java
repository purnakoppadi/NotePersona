package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.notepersona.enums.Platform;

import java.time.Instant;
import java.util.UUID;

/** One row of the profile page. If the platform is not connected, only the platform and its name are filled. */
public record PlatformAccountDto(
    UUID id,
    Platform platform,
    @JsonProperty("platform_name")
    String platformName,
    String username,
    @JsonProperty("profile_url")
    String profileUrl,
    @JsonProperty("last_synced_at")
    Instant lastSyncedAt,
    @JsonProperty("last_error")
    String lastError
) {
}

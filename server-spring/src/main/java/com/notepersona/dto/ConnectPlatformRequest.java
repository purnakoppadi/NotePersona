package com.notepersona.dto;

import com.notepersona.enums.Platform;
import jakarta.validation.constraints.NotNull;

/** Request to connect a platform or to change its username. The profile is a username or a profile link. */
public record ConnectPlatformRequest(
    @NotNull(message = "Choose a platform.")
    Platform platform,

    String profile
) {
}

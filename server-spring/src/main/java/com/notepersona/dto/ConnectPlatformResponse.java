package com.notepersona.dto;

/** Response after a platform is connected. The warning is null if everything is fine. */
public record ConnectPlatformResponse(PlatformAccountDto account, String warning) {
}

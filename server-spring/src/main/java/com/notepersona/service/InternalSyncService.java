package com.notepersona.service;

import com.notepersona.config.AppProperties;
import com.notepersona.exception.UnauthorizedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Starts the sync for all users if the caller knows the secret. GitHub Actions uses this every hour. */
@Service
public class InternalSyncService {

    private final AppProperties properties;
    private final PlatformSyncService platformSyncService;

    public InternalSyncService(AppProperties properties, PlatformSyncService platformSyncService) {
        this.properties = properties;
        this.platformSyncService = platformSyncService;
    }

    public void startSync(String secret) {
        if (!isCorrect(secret)) {
            throw new UnauthorizedException("Wrong or missing sync secret.");
        }
        platformSyncService.startFullSync();
    }

    /** If the server has no secret, nobody can start the sync. */
    private boolean isCorrect(String secret) {
        String expected = properties.getPlatforms().getSyncSecret();
        if (expected == null || expected.isBlank() || secret == null) {
            return false;
        }
        // isEqual always takes the same time, so nobody can guess the secret letter by letter
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
    }
}

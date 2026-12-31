package com.notepersona.scheduler;

import com.notepersona.service.PlatformSyncService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Looks for new solved problems of all users every hour.
 * The time and the on/off switch are in application.yml under app.platforms.
 */
@Component
@ConditionalOnProperty(name = "app.platforms.sync-enabled", havingValue = "true")
public class PlatformSyncScheduler {

    private final PlatformSyncService platformSyncService;

    public PlatformSyncScheduler(PlatformSyncService platformSyncService) {
        this.platformSyncService = platformSyncService;
    }

    @Scheduled(
            initialDelayString = "${app.platforms.sync-interval}",
            fixedDelayString = "${app.platforms.sync-interval}"
    )
    public void syncAllUsers() {
        platformSyncService.startFullSync();
    }
}

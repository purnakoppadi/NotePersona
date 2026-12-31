package com.notepersona.controller;

import com.notepersona.service.InternalSyncService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lets GitHub Actions start the hourly sync. It needs a secret header instead of a login. */
@RestController
@RequestMapping("/api/internal")
public class InternalSyncController {

    private final InternalSyncService internalSyncService;

    public InternalSyncController(InternalSyncService internalSyncService) {
        this.internalSyncService = internalSyncService;
    }

    @PostMapping("/sync")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void startSync(@RequestHeader(value = "X-Sync-Secret", required = false) String secret) {
        internalSyncService.startSync(secret);
    }
}

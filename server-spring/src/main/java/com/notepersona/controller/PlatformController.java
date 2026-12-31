package com.notepersona.controller;

import com.notepersona.dto.ConnectPlatformRequest;
import com.notepersona.dto.ConnectPlatformResponse;
import com.notepersona.dto.PlatformAccountDto;
import com.notepersona.security.UserPrincipal;
import com.notepersona.service.PlatformService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Receives all /api/platforms requests and passes them to PlatformService. */
@RestController
@RequestMapping("/api/platforms")
public class PlatformController {

    private final PlatformService platformService;

    public PlatformController(PlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping
    public List<PlatformAccountDto> listAccounts(@AuthenticationPrincipal UserPrincipal principal) {
        return platformService.listAccounts(principal.userId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConnectPlatformResponse connect(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ConnectPlatformRequest request
    ) {
        return platformService.connect(principal.userId(), request.platform(), request.profile());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAccount(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        platformService.removeAccount(principal.userId(), id);
    }

    @PostMapping("/sync")
    public List<PlatformAccountDto> sync(@AuthenticationPrincipal UserPrincipal principal) {
        return platformService.syncNow(principal.userId());
    }
}

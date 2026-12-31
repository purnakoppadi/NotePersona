package com.notepersona.controller;

import com.notepersona.dto.CloneStyleRequest;
import com.notepersona.dto.CloneStyleResponse;
import com.notepersona.dto.ProfileResponse;
import com.notepersona.dto.UpdateProfileRequest;
import com.notepersona.security.UserPrincipal;
import com.notepersona.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Receives all /api/profile requests and passes them to ProfileService. */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return profileService.getProfile(principal.userId());
    }

    @PutMapping
    public ProfileResponse updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return profileService.updateProfile(principal.userId(), request);
    }

    @PostMapping("/clone-style")
    public CloneStyleResponse cloneStyle(@Valid @RequestBody CloneStyleRequest request) {
        return profileService.cloneStyle(request);
    }
}

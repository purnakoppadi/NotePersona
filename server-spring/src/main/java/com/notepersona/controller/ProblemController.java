package com.notepersona.controller;

import com.notepersona.dto.SolvedProblemDto;
import com.notepersona.security.UserPrincipal;
import com.notepersona.service.PlatformService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Receives all /api/problems requests and passes them to PlatformService. */
@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final PlatformService platformService;

    public ProblemController(PlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping
    public List<SolvedProblemDto> listProblems(@AuthenticationPrincipal UserPrincipal principal) {
        return platformService.listProblems(principal.userId());
    }

    @PostMapping("/{id}/note")
    public SolvedProblemDto requestNote(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return platformService.requestNote(principal.userId(), id);
    }
}

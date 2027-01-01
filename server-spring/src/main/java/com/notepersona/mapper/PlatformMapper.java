package com.notepersona.mapper;

import com.notepersona.config.IndiaTime;
import com.notepersona.dto.DashboardPlatformDto;
import com.notepersona.dto.DashboardProblemDto;
import com.notepersona.dto.PlatformAccountDto;
import com.notepersona.dto.SolvedProblemDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.enums.SolvedDay;
import org.springframework.stereotype.Component;

/** Turns connected platforms and solved problems into DTOs. */
@Component
public class PlatformMapper {

    /** The account is null if the user did not connect this platform. */
    public PlatformAccountDto toAccountDto(Platform platform, PlatformAccount account) {
        if (account == null) {
            return new PlatformAccountDto(null, platform, platform.getDisplayName(), null, null, null, null);
        }
        return new PlatformAccountDto(
                account.getId(),
                platform,
                platform.getDisplayName(),
                account.getUsername(),
                platform.getProfileUrl(account.getUsername()),
                account.getLastSyncedAt(),
                account.getLastError()
        );
    }

    public SolvedProblemDto toProblemDto(SolvedProblem problem) {
        return new SolvedProblemDto(
                problem.getId(),
                problem.getPlatform(),
                problem.getPlatform().getDisplayName(),
                problem.getTitle(),
                problem.getUrl(),
                problem.getDifficulty(),
                problem.getTopics(),
                problem.getSolvedAt(),
                SolvedDay.of(problem.getSolvedAt(), IndiaTime.today()),
                problem.getNoteStatus(),
                problem.getNoteId(),
                problem.getError()
        );
    }

    public DashboardPlatformDto toDashboardPlatform(PlatformAccountDto account, int solvedCount) {
        return new DashboardPlatformDto(
                account.platform(),
                account.platformName(),
                account.username() != null,
                account.username(),
                solvedCount,
                account.lastSyncedAt(),
                account.lastError()
        );
    }

    public DashboardProblemDto toDashboardProblem(SolvedProblem problem, String category) {
        return new DashboardProblemDto(
                problem.getId(),
                problem.getTitle(),
                problem.getUrl(),
                problem.getPlatform(),
                problem.getPlatform().getDisplayName(),
                problem.getDifficulty(),
                category,
                problem.getSolvedAt(),
                problem.getNoteStatus(),
                problem.getNoteId()
        );
    }
}

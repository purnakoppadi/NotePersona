package com.notepersona.service;

import com.notepersona.config.IndiaTime;
import com.notepersona.dto.ActivityDayDto;
import com.notepersona.dto.DashboardPlatformDto;
import com.notepersona.dto.DashboardProblemDto;
import com.notepersona.dto.DashboardResponse;
import com.notepersona.dto.NoteRecordDto;
import com.notepersona.dto.PlatformAccountDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.mapper.PlatformMapper;
import com.notepersona.repository.SolvedProblemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Counts all numbers for the Dashboard. It loads the problems, platforms and notes once, and counts in Java. */
@Service
public class DashboardService {

    private static final int ACTIVITY_DAYS = 30;
    private static final int MAX_RECENT_PROBLEMS = 10;

    private final SolvedProblemRepository problemRepository;
    private final PlatformService platformService;
    private final NoteService noteService;
    private final PlatformMapper platformMapper;

    public DashboardService(
            SolvedProblemRepository problemRepository,
            PlatformService platformService,
            NoteService noteService,
            PlatformMapper platformMapper
    ) {
        this.problemRepository = problemRepository;
        this.platformService = platformService;
        this.noteService = noteService;
        this.platformMapper = platformMapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID userId) {
        LocalDate today = IndiaTime.today();
        // EPOCH is the year 1970, so these are all problems since the platforms were connected
        List<SolvedProblem> problems = problemRepository.findAllSince(userId, Instant.EPOCH);
        List<NoteRecordDto> notes = noteService.loadNotes(userId, null);
        Map<LocalDate, Integer> solvedPerDay = countPerDay(problems);

        return new DashboardResponse(
                countLastDays(solvedPerDay, today, 1),
                countLastDays(solvedPerDay, today, 7),
                problems.size(),
                notes.size(),
                countNotRevised(notes),
                countPending(problems),
                findCurrentStreak(solvedPerDay.keySet(), today),
                findBestStreak(solvedPerDay.keySet()),
                toPlatforms(platformService.listAccounts(userId), problems),
                noteService.countCategories(notes),
                toActivity(solvedPerDay, today),
                toRecentProblems(problems, notes)
        );
    }

    /** For example: 2026-12-31 -> 3. Days without a solved problem are not in the map. */
    private Map<LocalDate, Integer> countPerDay(List<SolvedProblem> problems) {
        Map<LocalDate, Integer> solvedPerDay = new HashMap<>();
        for (SolvedProblem problem : problems) {
            LocalDate day = IndiaTime.toDay(problem.getSolvedAt());
            solvedPerDay.put(day, solvedPerDay.getOrDefault(day, 0) + 1);
        }
        return solvedPerDay;
    }

    /** Today is included, so 1 means only today. */
    private int countLastDays(Map<LocalDate, Integer> solvedPerDay, LocalDate today, int days) {
        int count = 0;
        for (int daysAgo = 0; daysAgo < days; daysAgo++) {
            count += solvedPerDay.getOrDefault(today.minusDays(daysAgo), 0);
        }
        return count;
    }

    private int countNotRevised(List<NoteRecordDto> notes) {
        int count = 0;
        for (NoteRecordDto note : notes) {
            if (note.lastRevisedAt() == null) {
                count++;
            }
        }
        return count;
    }

    private int countPending(List<SolvedProblem> problems) {
        int count = 0;
        for (SolvedProblem problem : problems) {
            if (problem.getNoteStatus() == NoteStatus.PENDING) {
                count++;
            }
        }
        return count;
    }

    /** If nothing is solved today yet, the streak goes until yesterday, so it is not 0 in the morning. */
    private int findCurrentStreak(Set<LocalDate> solvedDays, LocalDate today) {
        LocalDate lastDay = solvedDays.contains(today) ? today : today.minusDays(1);
        return countStreak(solvedDays, lastDay);
    }

    private int findBestStreak(Set<LocalDate> solvedDays) {
        int best = 0;
        for (LocalDate day : solvedDays) {
            best = Math.max(best, countStreak(solvedDays, day));
        }
        return best;
    }

    /** Goes back day by day from the last day, and stops at the first day without a solved problem. */
    private int countStreak(Set<LocalDate> solvedDays, LocalDate lastDay) {
        int streak = 0;
        while (solvedDays.contains(lastDay.minusDays(streak))) {
            streak++;
        }
        return streak;
    }

    private List<DashboardPlatformDto> toPlatforms(List<PlatformAccountDto> accounts, List<SolvedProblem> problems) {
        List<DashboardPlatformDto> platforms = new ArrayList<>();
        for (PlatformAccountDto account : accounts) {
            int solvedCount = 0;
            for (SolvedProblem problem : problems) {
                if (problem.getPlatform() == account.platform()) {
                    solvedCount++;
                }
            }
            platforms.add(platformMapper.toDashboardPlatform(account, solvedCount));
        }
        return platforms;
    }

    /** The last 30 days, oldest first. Days without a solved problem have 0. */
    private List<ActivityDayDto> toActivity(Map<LocalDate, Integer> solvedPerDay, LocalDate today) {
        List<ActivityDayDto> activity = new ArrayList<>();
        for (int daysAgo = ACTIVITY_DAYS - 1; daysAgo >= 0; daysAgo--) {
            LocalDate day = today.minusDays(daysAgo);
            activity.add(new ActivityDayDto(day, solvedPerDay.getOrDefault(day, 0)));
        }
        return activity;
    }

    /** The problems are already sorted, newest first. The category comes from the note of the problem. */
    private List<DashboardProblemDto> toRecentProblems(List<SolvedProblem> problems, List<NoteRecordDto> notes) {
        Map<UUID, String> categories = new HashMap<>();
        for (NoteRecordDto note : notes) {
            categories.put(note.id(), note.category());
        }

        List<DashboardProblemDto> recentProblems = new ArrayList<>();
        for (SolvedProblem problem : problems.subList(0, Math.min(problems.size(), MAX_RECENT_PROBLEMS))) {
            recentProblems.add(platformMapper.toDashboardProblem(problem, categories.get(problem.getNoteId())));
        }
        return recentProblems;
    }
}

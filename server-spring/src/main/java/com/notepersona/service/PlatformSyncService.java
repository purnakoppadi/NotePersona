package com.notepersona.service;

import com.notepersona.client.PlatformClient;
import com.notepersona.config.AppProperties;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ApiException;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/** Finds new solved problems on the connected platforms and saves them. */
@Service
public class PlatformSyncService {

    private static final Logger log = LoggerFactory.getLogger(PlatformSyncService.class);

    private final PlatformAccountRepository accountRepository;
    private final SolvedProblemRepository problemRepository;
    private final List<PlatformClient> clients;
    private final AutoNoteService autoNoteService;
    private final ThreadPoolTaskExecutor syncExecutor;
    private final AppProperties properties;

    /** True while a full sync is running. */
    private final AtomicBoolean fullSyncRunning = new AtomicBoolean(false);

    public PlatformSyncService(
            PlatformAccountRepository accountRepository,
            SolvedProblemRepository problemRepository,
            List<PlatformClient> clients,
            AutoNoteService autoNoteService,
            ThreadPoolTaskExecutor syncExecutor,
            AppProperties properties
    ) {
        this.accountRepository = accountRepository;
        this.problemRepository = problemRepository;
        this.clients = clients;
        this.autoNoteService = autoNoteService;
        this.syncExecutor = syncExecutor;
        this.properties = properties;
    }

    /**
     * Syncs all users in the background, so the caller does not have to wait.
     * The scheduler and the internal endpoint both call this.
     */
    public void startFullSync() {
        // compareAndSet returns false if a full sync is already running. Then we skip the new one.
        if (fullSyncRunning.compareAndSet(false, true)) {
            syncExecutor.execute(this::syncAllUsers);
        } else {
            log.info("A full sync is already running, so the new one is skipped");
        }
    }

    private void syncAllUsers() {
        try {
            for (UUID userId : accountRepository.findUserIds()) {
                syncAccounts(userId, properties.getPlatforms().getPauseBetweenAccounts());
            }
        } finally {
            fullSyncRunning.set(false);
        }
    }

    /** Syncs all platforms of one user, without a pause because the user is waiting. */
    public void syncUser(UUID userId) {
        syncAccounts(userId, Duration.ZERO);
    }

    /** The pause protects the platforms from too many requests. */
    private void syncAccounts(UUID userId, Duration pause) {
        for (PlatformAccount account : accountRepository.findAllByUserId(userId)) {
            syncAccount(account.getId());
            sleep(pause);
        }
        autoNoteService.createPendingNotes(userId);
    }

    /** It is an error if the profile cannot be opened or the platform does not respond. */
    public List<RecentSolveDto> fetchSolves(Platform platform, String username) {
        return PlatformClient.find(clients, platform).fetchRecentSolves(username);
    }

    /**
     * Saves the new problems of one account. All of them wait for a note.
     * "synchronized": only one thread at a time, so a problem can never be saved twice.
     */
    public synchronized void saveNewProblems(PlatformAccount account, List<RecentSolveDto> solves) {
        addMissingTrackFrom(account);
        List<SolvedProblem> newProblems = findNewProblems(account, solves);

        // The user can remove the platform while we wait for its answer
        if (accountRepository.existsById(account.getId())) {
            problemRepository.saveAll(newProblems);
            account.setLastSyncedAt(Instant.now());
            account.setLastError(null);
            accountRepository.save(account);
        }
    }

    /** If it fails, the error is saved in the account, and the next account can continue. */
    private synchronized void syncAccount(UUID accountId) {
        try {
            PlatformAccount account = accountRepository.findById(accountId).orElse(null);
            if (account != null && !wasJustSynced(account)) {
                saveNewProblems(account, fetchSolves(account.getPlatform(), account.getUsername()));
            }
        } catch (DataIntegrityViolationException ex) {
            // Another server saved the same problem at the same moment. The next sync finds the rest.
            log.info("A problem was already saved by another server");
        } catch (RuntimeException ex) {
            saveError(accountId, ex);
        }
    }

    /** Keeps only problems that were solved since the start time, that are new for us, and that are DSA. */
    private List<SolvedProblem> findNewProblems(PlatformAccount account, List<RecentSolveDto> solves) {
        PlatformClient client = PlatformClient.find(clients, account.getPlatform());
        Set<String> knownSlugs = new HashSet<>(
                problemRepository.findSlugs(account.getUser().getId(), account.getPlatform()));

        List<SolvedProblem> newProblems = new ArrayList<>();
        // Oldest first, so a problem that was solved twice keeps its first date
        for (RecentSolveDto solve : solves.reversed()) {
            boolean isInTime = !solve.solvedAt().isBefore(account.getTrackFrom());
            // add() returns false if the slug is already in the set
            if (isInTime && knownSlugs.add(solve.slug()) && client.isDsaProblem(solve.slug())) {
                newProblems.add(newProblem(account, solve));
            }
        }
        return newProblems;
    }

    /**
     * Accounts from an older version have no start time. They continue on the day of their last check,
     * and their older problems without a note are removed.
     */
    private void addMissingTrackFrom(PlatformAccount account) {
        if (account.getTrackFrom() == null) {
            Instant lastCheck = account.getLastSyncedAt() == null ? Instant.now() : account.getLastSyncedAt();
            account.setTrackFrom(IndiaTime.startOf(IndiaTime.toDay(lastCheck)));
            problemRepository.deleteProblemsWithoutNote(
                    account.getUser().getId(), account.getPlatform(), account.getTrackFrom());
        }
    }

    private boolean wasJustSynced(PlatformAccount account) {
        Instant oneMinuteAgo = Instant.now().minus(1, ChronoUnit.MINUTES);
        return account.getLastSyncedAt() != null && account.getLastSyncedAt().isAfter(oneMinuteAgo);
    }

    /** The account and all notes stay. The user sees the message next to the platform. */
    private void saveError(UUID accountId, RuntimeException ex) {
        String message = ex.getMessage();
        if (!(ex instanceof ApiException)) {
            log.error("Sync failed", ex);
            message = "Something went wrong. Please try again later.";
        }

        PlatformAccount account = accountRepository.findById(accountId).orElse(null);
        if (account != null) {
            account.setLastError(message);
            accountRepository.save(account);
        }
    }

    private void sleep(Duration time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt(); // the server is shutting down
        }
    }

    private SolvedProblem newProblem(PlatformAccount account, RecentSolveDto solve) {
        SolvedProblem problem = new SolvedProblem();
        problem.setUser(account.getUser());
        problem.setPlatform(account.getPlatform());
        problem.setSlug(solve.slug());
        problem.setTitle(solve.title());
        problem.setUrl(solve.url());
        problem.setDifficulty(solve.difficulty());
        problem.setTopics(String.join(", ", solve.topics()));
        problem.setSolvedAt(solve.solvedAt());
        problem.setNoteStatus(NoteStatus.PENDING);
        return problem;
    }
}

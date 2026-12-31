package com.notepersona.service;

import com.notepersona.config.IndiaTime;
import com.notepersona.dto.ConnectPlatformResponse;
import com.notepersona.dto.PlatformAccountDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.dto.SolvedProblemDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ConflictException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.mapper.PlatformMapper;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Connects, lists and removes coding platforms. It also lists solved problems and asks for their notes. */
@Service
public class PlatformService {

    private final PlatformAccountRepository accountRepository;
    private final SolvedProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final ProfileLinkReader linkReader;
    private final PlatformSyncService syncService;
    private final AutoNoteService autoNoteService;
    private final PlatformMapper platformMapper;

    public PlatformService(
            PlatformAccountRepository accountRepository,
            SolvedProblemRepository problemRepository,
            UserRepository userRepository,
            ProfileLinkReader linkReader,
            PlatformSyncService syncService,
            AutoNoteService autoNoteService,
            PlatformMapper platformMapper
    ) {
        this.accountRepository = accountRepository;
        this.problemRepository = problemRepository;
        this.userRepository = userRepository;
        this.linkReader = linkReader;
        this.syncService = syncService;
        this.autoNoteService = autoNoteService;
        this.platformMapper = platformMapper;
    }

    /** One row for each platform, also for the ones that are not connected yet. */
    public List<PlatformAccountDto> listAccounts(UUID userId) {
        Map<Platform, PlatformAccount> accounts = new HashMap<>();
        for (PlatformAccount account : accountRepository.findAllByUserId(userId)) {
            accounts.put(account.getPlatform(), account);
        }

        List<PlatformAccountDto> rows = new ArrayList<>();
        for (Platform platform : Platform.values()) {
            rows.add(platformMapper.toAccountDto(platform, accounts.get(platform)));
        }
        return rows;
    }

    /**
     * Connects a platform, or changes its username. The profile is checked first:
     * if the platform cannot open it, everything stays as it was.
     */
    public ConnectPlatformResponse connect(UUID userId, Platform platform, String profile) {
        String username = linkReader.readUsername(platform, profile);
        List<RecentSolveDto> solves = syncService.fetchSolves(platform, username);

        PlatformAccount account = accountRepository.findByUserIdAndPlatform(userId, platform).orElse(null);
        if (account == null) {
            account = saveNewAccount(userId, platform, username);
        } else if (!account.getUsername().equalsIgnoreCase(username)) {
            // Another profile starts again from today
            removeAccount(userId, account.getId());
            account = saveNewAccount(userId, platform, username);
        }

        syncService.saveNewProblems(account, solves);
        autoNoteService.createPendingNotes(userId);
        String warning = solves.isEmpty() ? noSolvesWarning(platform) : null;
        return new ConnectPlatformResponse(platformMapper.toAccountDto(platform, account), warning);
    }

    /** Only problems that are solved today or later are saved for this account. */
    private PlatformAccount saveNewAccount(UUID userId, Platform platform, String username) {
        PlatformAccount account = new PlatformAccount();
        account.setUser(userRepository.getReferenceById(userId));
        account.setPlatform(platform);
        account.setUsername(username);
        account.setTrackFrom(IndiaTime.startOf(IndiaTime.today()));
        return accountRepository.save(account);
    }

    /** Notes stay. Problems with a note stay too, so the same note is not written again after a new connect. */
    @Transactional
    public void removeAccount(UUID userId, UUID accountId) {
        PlatformAccount account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found."));
        problemRepository.deleteProblemsWithoutNote(userId, account.getPlatform(), Instant.now());
        accountRepository.delete(account);
    }

    /** Looks for new solved problems now, and returns the rows with the new times and errors. */
    public List<PlatformAccountDto> syncNow(UUID userId) {
        syncService.syncUser(userId);
        return listAccounts(userId);
    }

    /** The solved problems of today and the 6 days before. */
    public List<SolvedProblemDto> listProblems(UUID userId) {
        Instant since = IndiaTime.startOf(IndiaTime.today().minusDays(6));
        return problemRepository.findAllSince(userId, since).stream()
                .map(platformMapper::toProblemDto)
                .toList();
    }

    /** Creates a note, or tries again after an error. The note is written in the background. */
    public SolvedProblemDto requestNote(UUID userId, UUID problemId) {
        SolvedProblem problem = problemRepository.findByIdAndUserId(problemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found."));
        if (problem.getNoteStatus() == NoteStatus.READY) {
            throw new ConflictException("This problem already has a note.");
        }

        problem.setNoteStatus(NoteStatus.PENDING);
        problem.setError(null);
        problemRepository.save(problem);
        autoNoteService.createPendingNotes(userId);
        return platformMapper.toProblemDto(problem);
    }

    private String noSolvesWarning(Platform platform) {
        return "Connected, but we could not see any solved problems. If you have solved some, make your profile"
                + " and submissions public on " + platform.getDisplayName() + ", then click Sync now.";
    }
}

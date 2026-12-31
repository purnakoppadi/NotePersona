package com.notepersona;

import com.notepersona.client.CodeChefClient;
import com.notepersona.client.GeeksForGeeksClient;
import com.notepersona.client.HackerRankClient;
import com.notepersona.client.LeetCodeClient;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.entity.User;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.scheduler.PlatformSyncScheduler;
import com.notepersona.service.AutoNoteService;
import com.notepersona.service.PlatformSyncService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests the rules for finding new solved problems, with fake platform answers. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformSyncTest {

    @Autowired
    private PlatformSyncService syncService;

    @Autowired
    private PlatformAccountRepository accountRepository;

    @Autowired
    private SolvedProblemRepository problemRepository;

    @Autowired
    private StyleProfileRepository styleProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private LeetCodeClient leetCodeClient;

    @MockitoBean
    private GeeksForGeeksClient geeksForGeeksClient;

    @MockitoBean
    private CodeChefClient codeChefClient;

    @MockitoBean
    private HackerRankClient hackerRankClient;

    @MockitoBean
    private AutoNoteService autoNoteService;

    private User user;

    @BeforeEach
    void setUp() {
        deleteEverything();
        when(leetCodeClient.getPlatform()).thenReturn(Platform.LEETCODE);
        when(leetCodeClient.isDsaProblem(any())).thenReturn(true);
        when(geeksForGeeksClient.getPlatform()).thenReturn(Platform.GEEKSFORGEEKS);
        when(codeChefClient.getPlatform()).thenReturn(Platform.CODECHEF);
        when(codeChefClient.isDsaProblem(any())).thenReturn(true);
        when(hackerRankClient.getPlatform()).thenReturn(Platform.HACKERRANK);
        user = saveUser("asha@example.com");
    }

    @AfterEach
    void deleteEverything() {
        problemRepository.deleteAll();
        accountRepository.deleteAll();
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ----- Which problems are saved -----

    @Test
    void onlyProblemsAfterTheStartTimeAreSaved() {
        saveAccount(Platform.LEETCODE, startOfDay(0));
        leetCodeReturns(
                solve("at-12-01-am", startOfDay(0).plusSeconds(60)),
                solve("at-11-59-pm-yesterday", startOfDay(0).minusSeconds(60)),
                solve("last-week", startOfDay(7)));

        syncService.syncUser(user.getId());

        assertThat(savedSlugs()).containsExactly("at-12-01-am");
        assertThat(problem("at-12-01-am").getNoteStatus()).isEqualTo(NoteStatus.PENDING);
        verify(autoNoteService).createPendingNotes(user.getId());
    }

    @Test
    void aMissedDayIsPickedUpLaterWithItsRealDate() {
        // Connected 3 days ago, and the server was off since the day before yesterday
        PlatformAccount account = saveAccount(Platform.LEETCODE, startOfDay(3));
        account.setLastSyncedAt(startOfDay(2).plus(9, ChronoUnit.HOURS));
        accountRepository.save(account);
        Instant yesterdayMorning = startOfDay(1).plus(10, ChronoUnit.HOURS);
        leetCodeReturns(solve("today", startOfDay(0)), solve("missed", yesterdayMorning), solve("too-old", startOfDay(4)));

        syncService.syncUser(user.getId());

        assertThat(savedSlugs()).containsExactlyInAnyOrder("today", "missed");
        assertThat(problem("missed").getSolvedAt()).isEqualTo(yesterdayMorning);
        assertThat(problem("missed").getNoteStatus()).isEqualTo(NoteStatus.PENDING);
        // The start time never moves forward
        assertThat(account(Platform.LEETCODE).getTrackFrom()).isEqualTo(startOfDay(3));
    }

    @Test
    void theSameProblemIsNeverSavedTwice() {
        PlatformAccount account = saveAccount(Platform.LEETCODE, startOfDay(1));
        Instant firstTime = startOfDay(1).plusSeconds(60);
        leetCodeReturns(solve("two-sum", startOfDay(0)), solve("two-sum", firstTime), solve("three-sum", startOfDay(0)));

        syncService.syncUser(user.getId());
        makeOlder(account);
        syncService.syncUser(user.getId());

        assertThat(savedSlugs()).containsExactlyInAnyOrder("two-sum", "three-sum");
        assertThat(problem("two-sum").getSolvedAt()).isEqualTo(firstTime);
    }

    @Test
    void sqlProblemsAreSkipped() {
        saveAccount(Platform.HACKERRANK, startOfDay(0));
        when(hackerRankClient.fetchRecentSolves(any())).thenReturn(List.of(
                solve("weather-station", startOfDay(0)), solve("sorting", startOfDay(0)), solve("old", startOfDay(1))));
        when(hackerRankClient.isDsaProblem("sorting")).thenReturn(true);

        syncService.syncUser(user.getId());

        assertThat(savedSlugs()).containsExactly("sorting");
        verify(hackerRankClient, never()).isDsaProblem("old"); // no request for problems that we do not need
    }

    @Test
    void anAccountFromAnOlderVersionContinuesOnTheDayOfItsLastCheck() {
        PlatformAccount account = saveAccount(Platform.LEETCODE, null);
        account.setLastSyncedAt(startOfDay(1).plus(20, ChronoUnit.HOURS));
        accountRepository.save(account);
        saveProblem("old-without-note", startOfDay(5), NoteStatus.NOT_REQUESTED);
        saveProblem("old-with-note", startOfDay(5), NoteStatus.READY);
        saveProblem("waiting", startOfDay(1).plusSeconds(60), NoteStatus.PENDING);
        leetCodeReturns(solve("yesterday", startOfDay(1).plusSeconds(120)), solve("old-without-note", startOfDay(5)));

        syncService.syncUser(user.getId());

        assertThat(account(Platform.LEETCODE).getTrackFrom()).isEqualTo(startOfDay(1));
        assertThat(savedSlugs()).containsExactlyInAnyOrder("old-with-note", "waiting", "yesterday");
    }

    // ----- Errors -----

    @Test
    void oneFailingPlatformDoesNotStopTheOthers() {
        saveAccount(Platform.LEETCODE, startOfDay(0));
        saveAccount(Platform.GEEKSFORGEEKS, startOfDay(0));
        saveAccount(Platform.CODECHEF, startOfDay(0));
        when(leetCodeClient.fetchRecentSolves(any()))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, "LeetCode is not responding"));
        when(geeksForGeeksClient.fetchRecentSolves(any())).thenThrow(new IllegalStateException("a bug"));
        when(codeChefClient.fetchRecentSolves(any())).thenReturn(List.of(solve("FLOW001", startOfDay(0))));

        syncService.syncUser(user.getId());

        assertThat(account(Platform.LEETCODE).getLastError()).isEqualTo("LeetCode is not responding");
        assertThat(account(Platform.GEEKSFORGEEKS).getLastError()).startsWith("Something went wrong");
        assertThat(account(Platform.CODECHEF).getLastError()).isNull();
        assertThat(savedSlugs()).containsExactly("FLOW001");
    }

    @Test
    void profileThatFailsLaterKeepsEverythingUntilItWorksAgain() {
        PlatformAccount account = saveAccount(Platform.LEETCODE, startOfDay(0));
        leetCodeReturns(solve("two-sum", startOfDay(0)));
        syncService.syncUser(user.getId());

        makeOlder(account);
        when(leetCodeClient.fetchRecentSolves(any())).thenThrow(new ResourceNotFoundException("Profile is private"));
        syncService.syncUser(user.getId());
        assertThat(account(Platform.LEETCODE).getLastError()).isEqualTo("Profile is private");
        assertThat(problemRepository.count()).isEqualTo(1);

        // A failed sync does not count, so the user can try again at once
        doReturn(List.of(solve("two-sum", startOfDay(0)))).when(leetCodeClient).fetchRecentSolves(any());
        syncService.syncUser(user.getId());
        assertThat(account(Platform.LEETCODE).getLastError()).isNull();
    }

    @Test
    void nothingIsSavedIfThePlatformWasRemovedInTheMeantime() {
        saveAccount(Platform.LEETCODE, startOfDay(0));
        when(leetCodeClient.fetchRecentSolves(any())).thenAnswer(call -> {
            accountRepository.deleteAll();
            return List.of(solve("two-sum", startOfDay(0)));
        });

        syncService.syncUser(user.getId());

        assertThat(accountRepository.count()).isEqualTo(0);
        assertThat(problemRepository.count()).isEqualTo(0);
    }

    // ----- When to sync -----

    @Test
    void accountSyncedLessThanOneMinuteAgoIsSkipped() {
        PlatformAccount account = saveAccount(Platform.LEETCODE, startOfDay(0));
        account.setLastSyncedAt(Instant.now().minus(50, ChronoUnit.SECONDS));
        accountRepository.save(account);

        syncService.syncUser(user.getId());

        verify(leetCodeClient, never()).fetchRecentSolves(any());
    }

    @Test
    void theSchedulerIsOffInTests() {
        assertThat(applicationContext.getBeansOfType(PlatformSyncScheduler.class)).isEmpty();
    }

    // ----- Helper methods -----

    /** 12:00 AM in India. 0 is today, 1 is yesterday. */
    private Instant startOfDay(int daysAgo) {
        return IndiaTime.startOf(IndiaTime.today().minusDays(daysAgo));
    }

    private User saveUser(String email) {
        User newUser = new User();
        newUser.setName("User");
        newUser.setEmail(email);
        newUser.setPasswordHash("hash");
        return userRepository.save(newUser);
    }

    private PlatformAccount saveAccount(Platform platform, Instant trackFrom) {
        PlatformAccount account = new PlatformAccount();
        account.setUser(user);
        account.setPlatform(platform);
        account.setUsername("asha");
        account.setTrackFrom(trackFrom);
        return accountRepository.save(account);
    }

    private void saveProblem(String slug, Instant solvedAt, NoteStatus noteStatus) {
        SolvedProblem problem = new SolvedProblem();
        problem.setUser(user);
        problem.setPlatform(Platform.LEETCODE);
        problem.setSlug(slug);
        problem.setTitle("Title");
        problem.setUrl("https://example.com/" + slug);
        problem.setSolvedAt(solvedAt);
        problem.setNoteStatus(noteStatus);
        problemRepository.save(problem);
    }

    /** The last sync was two minutes ago, so the account can be synced again. */
    private void makeOlder(PlatformAccount account) {
        PlatformAccount saved = accountRepository.findById(account.getId()).orElseThrow();
        saved.setLastSyncedAt(Instant.now().minus(2, ChronoUnit.MINUTES));
        accountRepository.save(saved);
    }

    private void leetCodeReturns(RecentSolveDto... solves) {
        when(leetCodeClient.fetchRecentSolves(any())).thenReturn(List.of(solves));
    }

    private RecentSolveDto solve(String slug, Instant solvedAt) {
        return new RecentSolveDto(slug, "Title", "https://example.com/" + slug, "Easy", solvedAt);
    }

    private List<String> savedSlugs() {
        return problemRepository.findAll().stream().map(SolvedProblem::getSlug).toList();
    }

    private SolvedProblem problem(String slug) {
        for (SolvedProblem problem : problemRepository.findAll()) {
            if (problem.getSlug().equals(slug)) {
                return problem;
            }
        }
        throw new AssertionError("No problem " + slug);
    }

    private PlatformAccount account(Platform platform) {
        return accountRepository.findByUserIdAndPlatform(user.getId(), platform).orElseThrow();
    }
}

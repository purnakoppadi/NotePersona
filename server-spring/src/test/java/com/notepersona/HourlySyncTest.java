package com.notepersona;

import com.notepersona.client.LeetCodeClient;
import com.notepersona.config.AppProperties;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.User;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.scheduler.PlatformSyncScheduler;
import com.notepersona.service.GeminiService;
import com.notepersona.service.PlatformSyncService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests the address that GitHub Actions calls every hour, and two syncs at the same time. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HourlySyncTest {

    private static final String SECRET = "test-sync-secret"; // the same as in application-test.yml

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppProperties properties;

    @Autowired
    private PlatformSyncService syncService;

    @Autowired
    private ThreadPoolTaskExecutor syncExecutor;

    @Autowired
    private ThreadPoolTaskExecutor noteExecutor;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private PlatformAccountRepository accountRepository;

    @Autowired
    private SolvedProblemRepository problemRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private LeetCodeClient leetCodeClient;

    @MockitoBean
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        deleteEverything();
        when(leetCodeClient.getPlatform()).thenReturn(Platform.LEETCODE);
        when(leetCodeClient.isDsaProblem(any())).thenReturn(true);
        when(leetCodeClient.fetchDetails(any()))
                .thenReturn(new ProblemDetailsDto(null, "Find two numbers.", "Easy", List.of("Array")));
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenReturn(new GeminiService.GeneratedNoteResult(
                        "model", TestNotes.fullNote("Two Sum", "Array", List.of("arrays"))));
    }

    @AfterEach
    void deleteEverything() {
        properties.getPlatforms().setSyncSecret(SECRET);
        noteRepository.deleteAll();
        problemRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ----- The secret -----

    @Test
    void correctSecretSyncsAllUsersInTheBackground() throws Exception {
        saveUserWithAccount("asha");
        saveUserWithAccount("ravi");
        when(leetCodeClient.fetchRecentSolves(any())).thenReturn(List.of(solveOfToday()));

        callSync(SECRET, 202);
        waitForBackgroundWork();

        assertThat(noteRepository.count()).isEqualTo(2);
        verify(leetCodeClient).fetchRecentSolves("asha");
        verify(leetCodeClient).fetchRecentSolves("ravi");
    }

    @Test
    void wrongOrMissingSecretIsRejected() throws Exception {
        saveUserWithAccount("asha");

        callSync("wrong", 401);
        callSync("", 401);
        mockMvc.perform(post("/api/internal/sync"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Wrong or missing sync secret."));

        waitForBackgroundWork();
        verify(leetCodeClient, never()).fetchRecentSolves(any());
    }

    @Test
    void aServerWithoutSecretRejectsEverything() throws Exception {
        for (String serverSecret : new String[] {"", " ", null}) {
            properties.getPlatforms().setSyncSecret(serverSecret);

            callSync("", 401);
            callSync(" ", 401);
            callSync(SECRET, 401);
            mockMvc.perform(post("/api/internal/sync")).andExpect(status().isUnauthorized());
        }
    }

    // ----- Two syncs at the same time -----

    @Test
    void aSecondFullSyncIsSkippedWhileOneIsRunning() throws Exception {
        saveUserWithAccount("asha");
        CountDownLatch finish = new CountDownLatch(1);
        when(leetCodeClient.fetchRecentSolves(any())).thenAnswer(call -> {
            finish.await();
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "LeetCode is not responding");
        });

        callSync(SECRET, 202);
        verify(leetCodeClient, timeout(10_000)).fetchRecentSolves(any()); // the first one is running now
        callSync(SECRET, 202);
        new PlatformSyncScheduler(syncService).syncAllUsers();
        finish.countDown();
        waitForBackgroundWork();
        verify(leetCodeClient, times(1)).fetchRecentSolves(any());

        // The first one is finished, so the next one works again
        callSync(SECRET, 202);
        waitForBackgroundWork();
        verify(leetCodeClient, times(2)).fetchRecentSolves(any());
    }

    @Test
    void twoSyncsAtTheSameTimeWriteOnlyOneNote() throws Exception {
        User user = saveUserWithAccount("asha");
        when(leetCodeClient.fetchRecentSolves(any())).thenAnswer(call -> {
            Thread.sleep(200);
            return List.of(solveOfToday());
        });

        // The hourly sync and "Sync now" run together
        callSync(SECRET, 202);
        syncService.syncUser(user.getId());
        waitForBackgroundWork();

        verify(geminiService, times(1)).generateStructuredNote(any(), any(), any(), any(), any(), any());
        assertThat(problemRepository.count()).isEqualTo(1);
        assertThat(noteRepository.count()).isEqualTo(1);
    }

    @Test
    void oneFailingUserDoesNotStopTheNextOne() throws Exception {
        saveUserWithAccount("asha");
        saveUserWithAccount("ravi");
        when(leetCodeClient.fetchRecentSolves("asha")).thenThrow(new IllegalStateException("a bug"));
        when(leetCodeClient.fetchRecentSolves("ravi")).thenThrow(new IllegalStateException("a bug"));

        callSync(SECRET, 202);
        waitForBackgroundWork();

        assertThat(accountRepository.findAll())
                .extracting(PlatformAccount::getLastError)
                .containsOnly("Something went wrong. Please try again later.");
        verify(leetCodeClient, times(2)).fetchRecentSolves(any());
        verify(geminiService, never()).generateStructuredNote(any(), any(), any(), any(), any(), any());
    }

    // ----- Helper methods -----

    /** Both executors have one thread. When an empty task is done, all work before it is done too. */
    private void waitForBackgroundWork() throws Exception {
        syncExecutor.submit(() -> { }).get(10, TimeUnit.SECONDS);
        noteExecutor.submit(() -> { }).get(10, TimeUnit.SECONDS);
    }

    private void callSync(String secret, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/internal/sync").header("X-Sync-Secret", secret))
                .andExpect(status().is(expectedStatus));
    }

    private User saveUserWithAccount(String name) {
        User user = new User();
        user.setName(name);
        user.setEmail(name + "@example.com");
        user.setPasswordHash("hash");
        userRepository.save(user);

        PlatformAccount account = new PlatformAccount();
        account.setUser(user);
        account.setPlatform(Platform.LEETCODE);
        account.setUsername(name);
        account.setTrackFrom(IndiaTime.startOf(IndiaTime.today()));
        accountRepository.save(account);
        return user;
    }

    private RecentSolveDto solveOfToday() {
        return new RecentSolveDto("two-sum", "Two Sum", "https://leetcode.com/problems/two-sum/", null,
                IndiaTime.startOf(IndiaTime.today()));
    }
}

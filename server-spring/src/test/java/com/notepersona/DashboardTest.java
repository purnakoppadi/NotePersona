package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.IndiaTime;
import com.notepersona.entity.Note;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.entity.User;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests all numbers of the Dashboard: counts, streaks, Indian days, and two separate users. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DashboardTest {

    private static final String EMAIL = "asha@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private PlatformAccountRepository accountRepository;

    @Autowired
    private SolvedProblemRepository problemRepository;

    @Autowired
    private StyleProfileRepository styleProfileRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private String token; // value for the Authorization header, for example "Bearer abc123"

    @BeforeEach
    void setUp() throws Exception {
        deleteEverything();
        token = registerAndGetToken(EMAIL);
        user = userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
    }

    @AfterEach
    void deleteEverything() {
        noteRepository.deleteAll();
        problemRepository.deleteAll();
        accountRepository.deleteAll();
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void newUserHasOnlyZeros() throws Exception {
        expectNoData(getDashboard(token));
    }

    // ----- Streak -----

    @Test
    void twoPlatformsOnTheSameDayAreOneStreakDay() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        connect(Platform.CODEFORCES, startOfDay(60));
        solve(Platform.LEETCODE, "two-sum", startOfDay(0));
        solve(Platform.CODEFORCES, "4A", startOfDay(0));

        getDashboard(token)
                .andExpect(jsonPath("$.solved_today").value(2))
                .andExpect(jsonPath("$.current_streak").value(1))
                .andExpect(jsonPath("$.best_streak").value(1));
    }

    @Test
    void theStreakContinuesIfNothingIsSolvedTodayYet() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "yesterday", startOfDay(1));
        solve(Platform.LEETCODE, "two-days-ago", startOfDay(2));

        getDashboard(token)
                .andExpect(jsonPath("$.solved_today").value(0))
                .andExpect(jsonPath("$.current_streak").value(2))
                .andExpect(jsonPath("$.best_streak").value(2));
    }

    @Test
    void oneMissedDayBreaksTheStreak() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        for (int daysAgo : new int[] {0, 2, 3, 4}) { // yesterday is missing
            solve(Platform.LEETCODE, "problem-" + daysAgo, startOfDay(daysAgo));
        }

        getDashboard(token)
                .andExpect(jsonPath("$.current_streak").value(1))
                .andExpect(jsonPath("$.best_streak").value(3));
    }

    @Test
    void theStreakIsZeroAfterTwoDaysWithoutASolvedProblem() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "two-days-ago", startOfDay(2));

        getDashboard(token)
                .andExpect(jsonPath("$.current_streak").value(0))
                .andExpect(jsonPath("$.best_streak").value(1));
    }

    // ----- Days -----

    @Test
    void timesCloseToMidnightCountOnTheCorrectDay() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "at-11-59-pm", startOfDay(0).minusSeconds(60));
        solve(Platform.LEETCODE, "at-12-01-am", startOfDay(0).plusSeconds(60));

        getDashboard(token)
                .andExpect(jsonPath("$.solved_today").value(1))
                .andExpect(jsonPath("$.current_streak").value(2))
                .andExpect(jsonPath("$.activity[28].solved_count").value(1))
                .andExpect(jsonPath("$.activity[29].solved_count").value(1));
    }

    @Test
    void activityAlwaysHasThirtyDays() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "first-day", startOfDay(29));
        solve(Platform.LEETCODE, "too-old", startOfDay(30));

        getDashboard(token)
                .andExpect(jsonPath("$.activity.length()").value(30))
                .andExpect(jsonPath("$.activity[0].date").value(IndiaTime.today().minusDays(29).toString()))
                .andExpect(jsonPath("$.activity[0].solved_count").value(1))
                .andExpect(jsonPath("$.activity[1].solved_count").value(0))
                .andExpect(jsonPath("$.activity[29].date").value(IndiaTime.today().toString()))
                .andExpect(jsonPath("$.activity[29].solved_count").value(0))
                .andExpect(jsonPath("$.total_solved").value(2));
    }

    @Test
    void theWeekHasSevenDaysIncludingToday() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "today", startOfDay(0));
        solve(Platform.LEETCODE, "six-days-ago", startOfDay(6));
        solve(Platform.LEETCODE, "seven-days-ago", startOfDay(7));

        getDashboard(token)
                .andExpect(jsonPath("$.solved_today").value(1))
                .andExpect(jsonPath("$.solved_this_week").value(2))
                .andExpect(jsonPath("$.total_solved").value(3));
    }

    // ----- Platforms, notes and problems -----

    @Test
    void platformsShowTheirCountAndTheLastCheck() throws Exception {
        PlatformAccount leetCode = connect(Platform.LEETCODE, startOfDay(1));
        leetCode.setLastSyncedAt(Instant.now());
        leetCode.setLastError("LeetCode is not responding right now. Please try again later.");
        accountRepository.save(leetCode);
        solve(Platform.LEETCODE, "today", startOfDay(0));
        solve(Platform.LEETCODE, "before-the-connection", startOfDay(2));
        solve(Platform.CODECHEF, "removed-platform", startOfDay(0));

        getDashboard(token)
                .andExpect(jsonPath("$.total_solved").value(1))
                .andExpect(jsonPath("$.platforms[*].solved_count", contains(1, 0, 0, 0, 0)))
                .andExpect(jsonPath("$.platforms[*].connected", contains(true, false, false, false, false)))
                .andExpect(jsonPath("$.platforms[0].platform_name").value("LeetCode"))
                .andExpect(jsonPath("$.platforms[0].username").value("asha"))
                .andExpect(jsonPath("$.platforms[0].last_checked_at").isNotEmpty())
                .andExpect(jsonPath("$.platforms[0].last_error").value(leetCode.getLastError()));
    }

    @Test
    void notesAreCountedWithTheirTopics() throws Exception {
        saveNote("Array", Instant.now());
        saveNote("Stack", null);
        saveNote(null, null); // an old note, its category is found with its pattern "Monotonic Stack"
        Note otherSubject = saveNote("Others", null);
        otherSubject.setSubject("OS");
        noteRepository.save(otherSubject);

        getDashboard(token)
                .andExpect(jsonPath("$.total_notes").value(3))
                .andExpect(jsonPath("$.not_revised").value(2))
                .andExpect(jsonPath("$.topics[*].category", contains("Stack", "Array")))
                .andExpect(jsonPath("$.topics[*].count", contains(2, 1)));
    }

    @Test
    void recentProblemsAreTheLatestTen() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        for (int daysAgo = 1; daysAgo <= 11; daysAgo++) {
            solve(Platform.LEETCODE, "problem-" + daysAgo, startOfDay(daysAgo));
        }
        Note note = saveNote("Hashing", null);
        SolvedProblem newest = solve(Platform.LEETCODE, "two-sum", startOfDay(0));
        newest.setNoteStatus(NoteStatus.READY);
        newest.setNoteId(note.getId());
        problemRepository.save(newest);

        getDashboard(token)
                .andExpect(jsonPath("$.pending_notes").value(11))
                .andExpect(jsonPath("$.recent_problems.length()").value(10))
                .andExpect(jsonPath("$.recent_problems[0].id").value(newest.getId().toString()))
                .andExpect(jsonPath("$.recent_problems[0].platform").value("LEETCODE"))
                .andExpect(jsonPath("$.recent_problems[0].category").value("Hashing"))
                .andExpect(jsonPath("$.recent_problems[0].note_status").value("READY"))
                .andExpect(jsonPath("$.recent_problems[0].note_id").value(note.getId().toString()))
                .andExpect(jsonPath("$.recent_problems[1].category").isEmpty())
                .andExpect(jsonPath("$.recent_problems[1].note_status").value("PENDING"))
                .andExpect(jsonPath("$.recent_problems[9].title").value("Title of problem-9"));
    }

    // ----- Two users -----

    @Test
    void oneUserCannotSeeTheDataOfAnotherUser() throws Exception {
        connect(Platform.LEETCODE, startOfDay(60));
        solve(Platform.LEETCODE, "two-sum", startOfDay(0));
        saveNote("Array", null);
        getDashboard(token).andExpect(jsonPath("$.total_solved").value(1));

        String otherToken = registerAndGetToken("ravi@example.com");
        expectNoData(getDashboard(otherToken));
    }

    // ----- Helper methods -----

    private void expectNoData(ResultActions dashboard) throws Exception {
        for (String number : new String[] {"solved_today", "solved_this_week", "total_solved", "total_notes",
                "not_revised", "pending_notes", "current_streak", "best_streak"}) {
            dashboard.andExpect(jsonPath("$." + number).value(0));
        }
        dashboard
                .andExpect(jsonPath("$.platforms[*].platform",
                        contains("LEETCODE", "GEEKSFORGEEKS", "CODECHEF", "HACKERRANK", "CODEFORCES")))
                .andExpect(jsonPath("$.platforms[*].connected", everyItem(is(false))))
                .andExpect(jsonPath("$.platforms[*].solved_count", everyItem(is(0))))
                .andExpect(jsonPath("$.topics").isEmpty())
                .andExpect(jsonPath("$.activity.length()").value(30))
                .andExpect(jsonPath("$.activity[*].solved_count", everyItem(is(0))))
                .andExpect(jsonPath("$.recent_problems").isEmpty());
    }

    /** 12:00 AM in India. 0 is today, 1 is yesterday. */
    private Instant startOfDay(int daysAgo) {
        return IndiaTime.startOf(IndiaTime.today().minusDays(daysAgo));
    }

    private PlatformAccount connect(Platform platform, Instant trackFrom) {
        PlatformAccount account = new PlatformAccount();
        account.setUser(user);
        account.setPlatform(platform);
        account.setUsername("asha");
        account.setTrackFrom(trackFrom);
        return accountRepository.save(account);
    }

    /** The note of a new problem is PENDING. */
    private SolvedProblem solve(Platform platform, String slug, Instant solvedAt) {
        SolvedProblem problem = new SolvedProblem();
        problem.setUser(user);
        problem.setPlatform(platform);
        problem.setSlug(slug);
        problem.setTitle("Title of " + slug);
        problem.setUrl("https://example.com/" + slug);
        problem.setSolvedAt(solvedAt);
        return problemRepository.save(problem);
    }

    private Note saveNote(String category, Instant lastRevisedAt) {
        Note note = new Note();
        note.setUser(user);
        note.setCategory(category);
        note.setTitle("Note");
        note.setRawInput("text");
        note.setGeneratedJson(TestNotes.OLD_NOTE_JSON);
        note.setLastRevisedAt(lastRevisedAt);
        return noteRepository.save(note);
    }

    private ResultActions getDashboard(String authorization) throws Exception {
        return mockMvc.perform(get("/api/dashboard").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
    }

    private String registerAndGetToken(String email) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("name", "User", "email", email, "password", "password123"));
        String answer = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(answer);
        return "Bearer " + json.get("token").asText();
    }
}

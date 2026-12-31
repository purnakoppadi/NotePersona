package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.CodeChefClient;
import com.notepersona.client.GeeksForGeeksClient;
import com.notepersona.client.LeetCodeClient;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.PlatformAccount;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.repository.PlatformAccountRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.service.AutoNoteService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests the profile rows, the messages for the user, the start day, and two separate users. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformConnectTest {

    private static final String LEETCODE_LINK = "https://leetcode.com/u/asha/";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlatformAccountRepository accountRepository;

    @Autowired
    private SolvedProblemRepository problemRepository;

    @Autowired
    private StyleProfileRepository styleProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private LeetCodeClient leetCodeClient;

    @MockitoBean
    private GeeksForGeeksClient geeksForGeeksClient;

    @MockitoBean
    private CodeChefClient codeChefClient;

    @MockitoBean
    private AutoNoteService autoNoteService;

    // Values for the Authorization header, for example "Bearer abc123"
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        deleteEverything();
        when(leetCodeClient.getPlatform()).thenReturn(Platform.LEETCODE);
        when(leetCodeClient.isDsaProblem(any())).thenReturn(true);
        when(geeksForGeeksClient.getPlatform()).thenReturn(Platform.GEEKSFORGEEKS);
        when(codeChefClient.getPlatform()).thenReturn(Platform.CODECHEF);
        tokenA = registerAndGetToken("usera@example.com");
        tokenB = registerAndGetToken("userb@example.com");
    }

    @AfterEach
    void deleteEverything() {
        problemRepository.deleteAll();
        accountRepository.deleteAll();
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ----- Messages -----

    @Test
    void theLinkMustBelongToThePlatformOfTheRow() throws Exception {
        for (String link : List.of("https://example.com/u/asha", "https://www.codechef.com/users/asha")) {
            connect(link)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Use your LeetCode username or profile link."));
        }
        expectNothingSaved();
        verify(leetCodeClient, never()).fetchRecentSolves(any());
    }

    @Test
    void problemLinkIsNotAProfileLink() throws Exception {
        connect("https://leetcode.com/problems/two-sum/")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "This is not a profile link. Open your LeetCode profile and copy that link."));
        expectNothingSaved();
    }

    @Test
    void thePlatformMustBeKnown() throws Exception {
        connect(null, "asha", tokenA)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Choose a platform."));
        connect("MYSPACE", "asha", tokenA).andExpect(status().isBadRequest());
    }

    @Test
    void unknownUserIsNotSaved() throws Exception {
        String message = "We could not open this LeetCode profile. Check the link and make sure your profile is public.";
        when(leetCodeClient.fetchRecentSolves("asha")).thenThrow(new ResourceNotFoundException(message));

        connect("asha").andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value(message));
        expectNothingSaved();
    }

    @Test
    void platformThatIsDownIsNotSaved() throws Exception {
        String message = "LeetCode is not responding right now. Please try again later.";
        when(leetCodeClient.fetchRecentSolves("asha"))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, message));

        connect("asha").andExpect(status().isBadGateway()).andExpect(jsonPath("$.error").value(message));
        expectNothingSaved();
    }

    @Test
    void profileWithoutAnySolvedProblemsIsSavedWithAWarning() throws Exception {
        leetCodeReturns();

        connect("asha")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.warning").value("Connected, but we could not see any solved problems."
                        + " If you have solved some, make your profile and submissions public on LeetCode,"
                        + " then click Sync now."));
        assertThat(accountRepository.count()).isEqualTo(1);
    }

    @Test
    void profileWithoutSolvedProblemsTodayIsNormal() throws Exception {
        leetCodeReturns(solve("old", startOfDay(3)));

        connect("asha").andExpect(status().isCreated()).andExpect(jsonPath("$.warning").isEmpty());
        assertThat(problemRepository.count()).isEqualTo(0);
    }

    // ----- Connect, change and remove -----

    @Test
    void connectSavesOnlyTheProblemsOfToday() throws Exception {
        leetCodeReturns(solve("today", startOfDay(0)), solve("yesterday", startOfDay(0).minusSeconds(60)));

        connect(LEETCODE_LINK).andExpect(status().isCreated()).andExpect(jsonPath("$.account.username").value("asha"));

        assertThat(account().getTrackFrom()).isEqualTo(startOfDay(0));
        listProblems()
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Title of today"))
                .andExpect(jsonPath("$[0].day").value("TODAY"))
                .andExpect(jsonPath("$[0].note_status").value("PENDING"));
    }

    @Test
    void thereIsOneRowForEachPlatform() throws Exception {
        leetCodeReturns(solve("today", startOfDay(0)));
        connect("asha").andExpect(status().isCreated());

        mockMvc.perform(get("/api/platforms").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].platform_name",
                        contains("LeetCode", "GeeksforGeeks", "CodeChef", "HackerRank", "Codeforces")))
                .andExpect(jsonPath("$[0].username").value("asha"))
                .andExpect(jsonPath("$[0].profile_url").value("https://leetcode.com/u/asha"))
                .andExpect(jsonPath("$[0].last_synced_at").isNotEmpty())
                .andExpect(jsonPath("$[0].last_error").isEmpty())
                .andExpect(jsonPath("$[1].id").isEmpty())
                .andExpect(jsonPath("$[1].username").isEmpty())
                .andExpect(jsonPath("$[1].profile_url").isEmpty());
    }

    @Test
    void aNewUsernameStartsAgainToday() throws Exception {
        connectLastWeek("asha");
        saveProblem("old-without-note", startOfDay(2), NoteStatus.PENDING);
        saveProblem("old-with-note", startOfDay(2), NoteStatus.READY);
        when(leetCodeClient.fetchRecentSolves("ravi")).thenReturn(
                List.of(solve("today", startOfDay(0)), solve("yesterday", startOfDay(1))));

        connect("ravi").andExpect(status().isCreated());

        assertThat(accountRepository.count()).isEqualTo(1);
        assertThat(account().getUsername()).isEqualTo("ravi");
        assertThat(account().getTrackFrom()).isEqualTo(startOfDay(0));
        assertThat(problemRepository.findAll()).extracting(SolvedProblem::getSlug)
                .containsExactlyInAnyOrder("old-with-note", "today");
        listProblems().andExpect(jsonPath("$.length()").value(1)); // "old-with-note" is from before the start day
    }

    @Test
    void theSameUsernameKeepsItsStartDay() throws Exception {
        connectLastWeek("asha");
        leetCodeReturns(solve("two-days-ago", startOfDay(2)));

        connect("https://leetcode.com/u/Asha/").andExpect(status().isCreated());

        assertThat(account().getTrackFrom()).isEqualTo(startOfDay(7));
        assertThat(problemRepository.findAll()).extracting(SolvedProblem::getSlug).containsExactly("two-days-ago");
    }

    @Test
    void aWrongNewUsernameChangesNothing() throws Exception {
        connectLastWeek("asha");
        saveProblem("waiting", startOfDay(2), NoteStatus.PENDING);
        when(leetCodeClient.fetchRecentSolves("nobody")).thenThrow(new ResourceNotFoundException("not found"));

        connect("nobody").andExpect(status().isNotFound());

        assertThat(account().getUsername()).isEqualTo("asha");
        assertThat(account().getTrackFrom()).isEqualTo(startOfDay(7));
        assertThat(problemRepository.count()).isEqualTo(1);
    }

    @Test
    void removeKeepsOnlyProblemsWithANoteAndANewConnectStartsToday() throws Exception {
        connectLastWeek("asha");
        saveProblem("with-note", startOfDay(2), NoteStatus.READY);
        saveProblem("failed", startOfDay(1), NoteStatus.FAILED);
        saveProblem("note-deleted", startOfDay(0), NoteStatus.NOT_REQUESTED);

        mockMvc.perform(delete("/api/platforms/" + account().getId()).header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isNoContent());

        assertThat(accountRepository.count()).isEqualTo(0);
        assertThat(problemRepository.findAll()).extracting(SolvedProblem::getSlug).containsExactly("with-note");
        listProblems().andExpect(jsonPath("$.length()").value(0));

        leetCodeReturns(solve("with-note", startOfDay(0)), solve("failed", startOfDay(1)));
        connect("asha").andExpect(status().isCreated());
        assertThat(account().getTrackFrom()).isEqualTo(startOfDay(0));
        assertThat(problemRepository.count()).isEqualTo(1); // "with-note" is not saved twice
    }

    // ----- The list of solved problems -----

    @Test
    void theListShowsTheLastSevenDays() throws Exception {
        connectLastWeek("asha");
        saveProblem("today", startOfDay(0), NoteStatus.READY);
        saveProblem("at-11-59-pm", startOfDay(0).minusSeconds(60), NoteStatus.READY);
        saveProblem("six-days-ago", startOfDay(6), NoteStatus.READY);
        saveProblem("seven-days-ago", startOfDay(7), NoteStatus.READY);

        listProblems()
                .andExpect(jsonPath("$[*].title",
                        contains("Title of today", "Title of at-11-59-pm", "Title of six-days-ago")))
                .andExpect(jsonPath("$[*].day", contains("TODAY", "YESTERDAY", "EARLIER")));
    }

    // ----- Create or retry a note -----

    @Test
    void noteCanBeCreatedOrRetriedButNotTwice() throws Exception {
        leetCodeReturns(solve("two-sum", startOfDay(0)));
        connect("asha").andExpect(status().isCreated());
        SolvedProblem problem = problemRepository.findAll().get(0);
        problem.setNoteStatus(NoteStatus.FAILED);
        problem.setError("Some error");
        problemRepository.save(problem);

        requestNote(problem, tokenA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note_status").value("PENDING"))
                .andExpect(jsonPath("$.error").isEmpty());

        problem.setNoteStatus(NoteStatus.READY);
        problemRepository.save(problem);
        requestNote(problem, tokenA).andExpect(status().isConflict());
    }

    // ----- Two users -----

    @Test
    void otherUserCannotSeeOrChangeAnything() throws Exception {
        leetCodeReturns(solve("two-sum", startOfDay(0)));
        connect("asha").andExpect(status().isCreated());

        mockMvc.perform(get("/api/platforms").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").isEmpty());
        mockMvc.perform(get("/api/problems").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(delete("/api/platforms/" + account().getId()).header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isNotFound());
        requestNote(problemRepository.findAll().get(0), tokenB).andExpect(status().isNotFound());

        // User B can connect the same profile, and gets an own copy
        connect("LEETCODE", "asha", tokenB).andExpect(status().isCreated());
        assertThat(problemRepository.count()).isEqualTo(2);
    }

    // ----- Helper methods -----

    /** 12:00 AM in India. 0 is today, 1 is yesterday. */
    private Instant startOfDay(int daysAgo) {
        return IndiaTime.startOf(IndiaTime.today().minusDays(daysAgo));
    }

    private void leetCodeReturns(RecentSolveDto... solves) {
        when(leetCodeClient.fetchRecentSolves(any())).thenReturn(List.of(solves));
    }

    private RecentSolveDto solve(String slug, Instant solvedAt) {
        return new RecentSolveDto(slug, "Title of " + slug, "https://leetcode.com/problems/" + slug + "/", null, solvedAt);
    }

    /** User A connected LeetCode 7 days ago. */
    private void connectLastWeek(String username) throws Exception {
        leetCodeReturns();
        connect(username).andExpect(status().isCreated());
        PlatformAccount account = account();
        account.setTrackFrom(startOfDay(7));
        accountRepository.save(account);
    }

    private void saveProblem(String slug, Instant solvedAt, NoteStatus noteStatus) {
        SolvedProblem problem = new SolvedProblem();
        problem.setUser(account().getUser());
        problem.setPlatform(Platform.LEETCODE);
        problem.setSlug(slug);
        problem.setTitle("Title of " + slug);
        problem.setUrl("https://leetcode.com/problems/" + slug + "/");
        problem.setSolvedAt(solvedAt);
        problem.setNoteStatus(noteStatus);
        problemRepository.save(problem);
    }

    private PlatformAccount account() {
        return accountRepository.findAll().get(0);
    }

    /** User A fills the LeetCode row. */
    private ResultActions connect(String profile) throws Exception {
        return connect("LEETCODE", profile, tokenA);
    }

    private ResultActions connect(String platform, String profile, String token) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("platform", platform);
        body.put("profile", profile);
        return mockMvc.perform(post("/api/platforms")
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private ResultActions listProblems() throws Exception {
        return mockMvc.perform(get("/api/problems").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk());
    }

    private ResultActions requestNote(SolvedProblem problem, String token) throws Exception {
        return mockMvc.perform(post("/api/problems/" + problem.getId() + "/note")
                .header(HttpHeaders.AUTHORIZATION, token));
    }

    private void expectNothingSaved() {
        assertThat(accountRepository.count()).isEqualTo(0);
        assertThat(problemRepository.count()).isEqualTo(0);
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

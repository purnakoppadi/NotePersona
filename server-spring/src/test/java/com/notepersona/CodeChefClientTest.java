package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.CodeChefClient;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.mapper.HtmlMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests CodeChefClient with a fake CodeChef server, so no real request is made. */
class CodeChefClientTest {

    private static final String CONTEST_LINK = "https://www.codechef.com/START271D/problems/DBLSCAN";
    private static final String CONTEST_DETAILS = "https://www.codechef.com/api/contests/START271D/problems/DBLSCAN";
    private static final String PRACTICE_DETAILS = "https://www.codechef.com/api/contests/PRACTICE/problems/DBLSCAN";
    private static final String NO_ACTIVITY = "<tr ><td colspan='5' title='No Recent Activity'>No Recent Activity</td></tr>";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockRestServiceServer server;
    private CodeChefClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CodeChefClient(builder.build(), objectMapper, new HtmlMapper());
    }

    @Test
    void keepsOnlyAcceptedProblems() throws Exception {
        answerPage(0, 1, row("01:52 AM 06/08/24", "/START01/problems/FLOW001", "accepted")
                + row("01:50 AM 06/08/24", "/problems/HALF", "partially accepted")
                + row("01:40 AM 06/08/24", "/problems/WRONG", "wrong answer"));

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        // 01:52 in India is 20:22 UTC of the day before
        assertThat(solves).containsExactly(new RecentSolveDto("FLOW001", "FLOW001",
                "https://www.codechef.com/START01/problems/FLOW001", null, Instant.parse("2024-08-05T20:22:00Z")));
    }

    @Test
    void readsBothTimeFormatsAndSkipsUnknownOnes() throws Exception {
        answerPage(0, 1, row("5 min ago", "/problems/A", "accepted")
                + row("2 hours ago", "/problems/B", "accepted")
                + row("09:13 PM 28/12/26", "/problems/C", "accepted")
                + row("some day", "/problems/D", "accepted"));

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).extracting(RecentSolveDto::slug).containsExactly("A", "B", "C");
        assertThat(solves.get(2).solvedAt()).isEqualTo(Instant.parse("2026-12-28T15:43:00Z"));
        Instant now = Instant.now();
        assertThat(solves.get(0).solvedAt()).isCloseTo(now.minus(Duration.ofMinutes(5)), within(Duration.ofSeconds(30)));
        assertThat(solves.get(1).solvedAt()).isCloseTo(now.minus(Duration.ofHours(2)), within(Duration.ofSeconds(30)));
    }

    @Test
    void readsAtMostThreePages() throws Exception {
        for (int page = 0; page < 3; page++) {
            answerPage(page, 9, row("01:52 AM 06/08/24", "/problems/P" + page, "accepted"));
        }

        assertThat(client.fetchRecentSolves("asha")).hasSize(3);
        server.verify();
    }

    @Test
    void unknownUserIsNotFound() throws Exception {
        answerPage(0, 1, NO_ACTIVITY);
        server.expect(requestTo("https://www.codechef.com/users/asha")).andRespond(withStatus(HttpStatus.FOUND));

        ResourceNotFoundException error = assertThrows(
                ResourceNotFoundException.class, () -> client.fetchRecentSolves("asha"));

        assertThat(error).hasMessage("We could not open this CodeChef profile."
                + " Check the link and make sure your profile is public.");
    }

    @Test
    void userWithoutActivityHasAnEmptyList() throws Exception {
        answerPage(0, 1, NO_ACTIVITY);
        server.expect(requestTo("https://www.codechef.com/users/asha"))
                .andRespond(withSuccess("<html>Profile</html>", MediaType.TEXT_HTML));

        assertThat(client.fetchRecentSolves("asha")).isEmpty();
    }

    @Test
    void blockedOrBrokenAnswersAreNotResponding() throws Exception {
        for (int status : List.of(403, 429, 500, 503)) {
            server.reset();
            server.expect(requestTo(pageUrl(0))).andRespond(withStatus(HttpStatusCode.valueOf(status)));
            expectNotResponding();
        }
        server.reset();
        server.expect(requestTo(pageUrl(0))).andRespond(withSuccess("<html>Blocked</html>", MediaType.TEXT_HTML));
        expectNotResponding();

        // The list works, but the check of the profile page fails
        server.reset();
        answerPage(0, 1, NO_ACTIVITY);
        server.expect(requestTo("https://www.codechef.com/users/asha")).andRespond(withStatus(HttpStatus.FORBIDDEN));
        expectNotResponding();
    }

    @Test
    void readsProblemDetailsWithTheContestCode() {
        server.expect(requestTo(CONTEST_DETAILS)).andRespond(withSuccess("""
                {"problem_name": "Double Scan", "problem_author": "admin", "difficulty_rating": 400,
                 "user_tags": ["admin", "Implementation"],
                 "problemComponents": {"statement": "Add $A$ and $B$.", "inputFormat": "Two integers.",
                   "outputFormat": "The sum.", "constraints": "- $1 \\\\leq T \\\\leq 10^5$"}}
                """, MediaType.APPLICATION_JSON));

        ProblemDetailsDto details = client.fetchDetails(problem(CONTEST_LINK));

        assertThat(details.title()).isEqualTo("Double Scan");
        assertThat(details.difficulty()).isEqualTo("400");
        assertThat(details.topics()).containsExactly("Implementation"); // without the author
        assertThat(details.statement()).startsWith("Add $A$ and $B$.")
                .contains("Input:\nTwo integers.", "Output:\nThe sum.", "10^5");
    }

    @Test
    void triesPracticeIfTheContestFails() {
        for (HttpStatus status : List.of(HttpStatus.NOT_FOUND, HttpStatus.FORBIDDEN, HttpStatus.BAD_GATEWAY)) {
            server.reset();
            server.expect(requestTo(CONTEST_DETAILS)).andRespond(withStatus(status));
            server.expect(requestTo(PRACTICE_DETAILS)).andRespond(withSuccess(
                    "{\"problem_name\": \"Double Scan\", \"problemComponents\": {\"statement\": \"Scan twice.\"}}",
                    MediaType.APPLICATION_JSON));

            assertThat(client.fetchDetails(problem(CONTEST_LINK)).statement()).startsWith("Scan twice.");
        }
    }

    @Test
    void thereIsNoStatementIfContestAndPracticeFail() {
        server.expect(requestTo(CONTEST_DETAILS)).andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(requestTo(PRACTICE_DETAILS)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        ProblemDetailsDto details = client.fetchDetails(problem(CONTEST_LINK));

        assertThat(details.statement()).isEmpty();
        assertThat(details.title()).isNull();
        assertThat(details.topics()).isEmpty();
    }

    @Test
    void problemWithoutAContestUsesPracticeOnlyOnce() {
        server.expect(requestTo(PRACTICE_DETAILS)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        ProblemDetailsDto details = client.fetchDetails(problem("https://www.codechef.com/problems/DBLSCAN"));

        assertThat(details.statement()).isEmpty();
        server.verify();
    }

    private String pageUrl(int page) {
        return "https://www.codechef.com/recent/user?page=" + page + "&user_handle=asha";
    }

    /** CodeChef sends JSON with a piece of HTML inside, but says that it is text/html. */
    private void answerPage(int page, int maxPage, String rows) throws Exception {
        String html = "<div><table><thead><tr><th>Time</th></tr></thead><tbody>" + rows + "</tbody></table></div>";
        String json = objectMapper.writeValueAsString(Map.of("max_page", maxPage, "content", html));
        server.expect(requestTo(pageUrl(page))).andRespond(withSuccess(json, MediaType.TEXT_HTML));
    }

    private String row(String time, String link, String result) {
        return "<tr ><td title='" + time + "'><span class='tooltiptext'>" + time + "</span></td>"
                + "<td title='X'><a href='" + link + "' title=''>X</a></td>"
                + "<td title='(100)'><span title='" + result + "'><img src='x.gif'><span>(100)</span></span></td>"
                + "<td title='C++'>C++</td><td title='View'><a class='disabled'>View</a></td></tr>";
    }

    private void expectNotResponding() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("CodeChef is not responding right now. Please try again later.");
    }

    private SolvedProblem problem(String url) {
        SolvedProblem problem = new SolvedProblem();
        problem.setSlug("DBLSCAN");
        problem.setUrl(url);
        return problem;
    }
}

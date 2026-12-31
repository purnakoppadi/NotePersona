package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.HackerRankClient;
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
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests HackerRankClient with a fake HackerRank server, so no real request is made. */
class HackerRankClientTest {

    private static final String SOLVED_URL =
            "https://www.hackerrank.com/rest/hackers/asha/recent_challenges?limit=20&response_version=v2";
    private static final String DETAILS_URL = "https://www.hackerrank.com/rest/contests/master/challenges/";

    private MockRestServiceServer server;
    private HackerRankClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new HackerRankClient(builder.build(), new ObjectMapper(), new HtmlMapper());
    }

    @Test
    void readsSolvedProblemsButNotTheOnesOfContests() {
        answer(SOLVED_URL, """
                {"models": [
                  {"name": "Simple Array Sum", "ch_slug": "simple-array-sum", "con_slug": "master",
                   "created_at": "2026-12-30T18:31:08.000+00:00"},
                  {"name": "Contest Problem", "ch_slug": "contest-problem", "con_slug": "projecteuler",
                   "created_at": "2026-12-30T18:00:00.000+00:00"},
                  {"name": "No Time", "ch_slug": "no-time", "con_slug": "master", "created_at": null}
                ]}
                """);

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).containsExactly(new RecentSolveDto("simple-array-sum", "Simple Array Sum",
                "https://www.hackerrank.com/challenges/simple-array-sum/problem", null,
                Instant.parse("2026-12-30T18:31:08Z")));
    }

    @Test
    void onlyAlgorithmsAndDataStructuresAreDsa() {
        answer(DETAILS_URL + "sorting", "{\"model\": {\"track\": {\"track_slug\": \"algorithms\"}}}");
        answer(DETAILS_URL + "linked-list", "{\"model\": {\"track\": {\"track_slug\": \"data-structures\"}}}");
        answer(DETAILS_URL + "weather-station", "{\"model\": {\"track\": {\"track_slug\": \"sql\"}}}");

        assertThat(client.isDsaProblem("sorting")).isTrue();
        assertThat(client.isDsaProblem("linked-list")).isTrue();
        assertThat(client.isDsaProblem("weather-station")).isFalse();
    }

    @Test
    void hackerRankIsAskedOnlyOnceAboutASkippedProblem() {
        server.expect(ExpectedCount.once(), requestTo(DETAILS_URL + "weather-station")).andRespond(
                withSuccess("{\"model\": {\"track\": {\"track_slug\": \"sql\"}}}", MediaType.APPLICATION_JSON));

        assertThat(client.isDsaProblem("weather-station")).isFalse();
        assertThat(client.isDsaProblem("weather-station")).isFalse(); // a second request would fail the test
    }

    @Test
    void anIncompleteAnswerIsCheckedAgainAtTheNextSync() {
        answer(DETAILS_URL + "sorting", "{\"message\": \"Try again\"}");
        answer(DETAILS_URL + "sorting", "{\"model\": {\"track\": {\"track_slug\": \"algorithms\"}}}");

        assertThat(client.isDsaProblem("sorting")).isFalse();
        assertThat(client.isDsaProblem("sorting")).isTrue();
    }

    @Test
    void readsProblemDetails() {
        answer(DETAILS_URL + "simple-array-sum", """
                {"model": {
                  "problem_statement": "Find the sum of $n$ numbers.\\n\\n- $n \\\\leq 10^5$",
                  "difficulty_name": "Easy",
                  "track": {"name": "Warmup", "track_name": "Algorithms", "track_slug": "algorithms"}
                }}
                """);

        ProblemDetailsDto details = client.fetchDetails(problem("simple-array-sum"));

        assertThat(details.statement()).startsWith("Find the sum of $n$ numbers.").contains("10^5");
        assertThat(details.difficulty()).isEqualTo("Easy");
        assertThat(details.topics()).containsExactly("Warmup");
    }

    @Test
    void missingProblemPageHasNoStatement() {
        server.expect(requestTo(DETAILS_URL + "gone")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.fetchDetails(problem("gone")).statement()).isEmpty();
    }

    @Test
    void unknownUserIsNotFound() {
        server.expect(requestTo(SOLVED_URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        ResourceNotFoundException error = assertThrows(
                ResourceNotFoundException.class, () -> client.fetchRecentSolves("asha"));

        assertThat(error).hasMessage("We could not open this HackerRank profile."
                + " Check the link and make sure your profile is public.");
    }

    @Test
    void userWithoutActivityHasAnEmptyList() {
        answer(SOLVED_URL, "{\"models\": [], \"cursor\": null}");

        assertThat(client.fetchRecentSolves("asha")).isEmpty();
    }

    @Test
    void blockedOrBrokenAnswersAreNotResponding() {
        for (int status : List.of(403, 429, 500, 503)) {
            server.reset();
            server.expect(requestTo(SOLVED_URL)).andRespond(withStatus(HttpStatusCode.valueOf(status)));
            expectNotResponding();
        }
        for (String body : List.of("<html>Blocked</html>", "", "{}")) {
            server.reset();
            answer(SOLVED_URL, body);
            expectNotResponding();
        }
    }

    private void answer(String url, String body) {
        server.expect(requestTo(url)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private void expectNotResponding() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("HackerRank is not responding right now. Please try again later.");
    }

    private SolvedProblem problem(String slug) {
        SolvedProblem problem = new SolvedProblem();
        problem.setSlug(slug);
        return problem;
    }
}

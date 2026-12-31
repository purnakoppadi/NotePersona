package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.LeetCodeClient;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
import com.notepersona.mapper.HtmlMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests LeetCodeClient with a fake LeetCode server, so no real request is made. */
class LeetCodeClientTest {

    private static final String URL = "https://leetcode.com/graphql";

    private MockRestServiceServer server;
    private LeetCodeClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new LeetCodeClient(builder.build(), new ObjectMapper(), new HtmlMapper());
    }

    @Test
    void readsSolvedProblems() {
        server.expect(requestTo(URL))
                .andExpect(jsonPath("$.variables.username").value("asha"))
                .andRespond(withSuccess("""
                        {"data": {
                          "matchedUser": {"username": "asha"},
                          "recentAcSubmissionList": [
                            {"title": "Two Sum", "titleSlug": "two-sum", "timestamp": "1798544613"}
                          ]
                        }}
                        """, MediaType.APPLICATION_JSON));

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).containsExactly(new RecentSolveDto("two-sum", "Two Sum",
                "https://leetcode.com/problems/two-sum/", null, Instant.ofEpochSecond(1798544613)));
    }

    @Test
    void unknownUserIsNotFound() {
        answer("""
                {"errors": [{"message": "That user does not exist."}],
                 "data": {"matchedUser": null, "recentAcSubmissionList": []}}
                """);

        ResourceNotFoundException error = assertThrows(
                ResourceNotFoundException.class, () -> client.fetchRecentSolves("nobody"));

        assertThat(error).hasMessage("We could not open this LeetCode profile."
                + " Check the link and make sure your profile is public.");
    }

    @Test
    void hiddenSubmissionsGiveAnEmptyList() {
        answer("{\"data\": {\"matchedUser\": {\"username\": \"asha\"}, \"recentAcSubmissionList\": []}}");

        assertThat(client.fetchRecentSolves("asha")).isEmpty();
    }

    @Test
    void blockedOrBrokenAnswersAreNotResponding() {
        for (int status : List.of(400, 403, 429, 500, 503)) {
            server.reset();
            server.expect(requestTo(URL)).andRespond(withStatus(HttpStatusCode.valueOf(status)));
            expectNotResponding();
        }
        for (String body : List.of("<html>Just a moment...</html>", "", "{\"data\": null}")) {
            server.reset();
            answer(body);
            expectNotResponding();
        }
        server.reset();
        server.expect(requestTo(URL)).andRespond(withException(new SocketTimeoutException("too slow")));
        expectNotResponding();
    }

    @Test
    void readsProblemDetails() {
        answer("""
                {"data": {"question": {
                  "difficulty": "Easy",
                  "content": "<p>Return the indices.</p><ul><li><code>n &lt;= 10<sup>4</sup></code></li></ul>",
                  "topicTags": [{"name": "Array"}, {"name": "Hash Table"}]
                }}}
                """);

        ProblemDetailsDto details = client.fetchDetails(problem("two-sum"));

        assertThat(details.statement()).startsWith("Return the indices.").contains("n <= 10^4");
        assertThat(details.difficulty()).isEqualTo("Easy");
        assertThat(details.topics()).containsExactly("Array", "Hash Table");
    }

    @Test
    void premiumProblemHasNoStatement() {
        answer("{\"data\": {\"question\": {\"difficulty\": \"Hard\", \"content\": null, \"topicTags\": []}}}");

        ProblemDetailsDto details = client.fetchDetails(problem("premium"));

        assertThat(details.statement()).isEmpty();
        assertThat(details.difficulty()).isEqualTo("Hard");
    }

    private void answer(String body) {
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private void expectNotResponding() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("LeetCode is not responding right now. Please try again later.");
    }

    private SolvedProblem problem(String slug) {
        SolvedProblem problem = new SolvedProblem();
        problem.setSlug(slug);
        return problem;
    }
}

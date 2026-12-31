package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.GeeksForGeeksClient;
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

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests GeeksForGeeksClient with a fake GeeksforGeeks server, so no real request is made. */
class GeeksForGeeksClientTest {

    private static final String SOLVED_URL = "https://practiceapi.geeksforgeeks.org/api/v1/user/problems/submissions/";
    private static final String DETAILS_URL = "https://practiceapi.geeksforgeeks.org/api/v1/problems/two-sum/";

    private MockRestServiceServer server;
    private GeeksForGeeksClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new GeeksForGeeksClient(builder.build(), new ObjectMapper(), new HtmlMapper());
    }

    @Test
    void readsSolvedProblemsNewestFirst() {
        server.expect(requestTo(SOLVED_URL))
                .andExpect(jsonPath("$.handle").value("asha"))
                .andRespond(withSuccess("""
                        {"status": "success", "message": "", "count": 3, "result": {
                          "Easy": {
                            "700005": {"slug": "reverse-list", "pname": "Reverse List", "user_subtime": "2026-12-01 05:30:00"},
                            "700006": {"slug": "no-time", "pname": "No Time", "user_subtime": null}
                          },
                          "Hard": {
                            "708157": {"slug": "max-toys", "pname": "Max Toys", "user_subtime": "2026-12-30 23:44:01"}
                          }
                        }}
                        """, MediaType.APPLICATION_JSON));

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        // 05:30 in India is 00:00 UTC. The problem without a time is left out.
        assertThat(solves).containsExactly(
                new RecentSolveDto("max-toys", "Max Toys", "https://www.geeksforgeeks.org/problems/max-toys/1",
                        "Hard", Instant.parse("2026-12-30T18:14:01Z")),
                new RecentSolveDto("reverse-list", "Reverse List", "https://www.geeksforgeeks.org/problems/reverse-list/1",
                        "Easy", Instant.parse("2026-12-01T00:00:00Z")));
    }

    @Test
    void returnsAtMostTwentyProblems() {
        StringBuilder problems = new StringBuilder();
        for (int i = 10; i < 40; i++) {
            problems.append(i == 10 ? "" : ",").append("\"").append(i).append("\": {\"slug\": \"p").append(i)
                    .append("\", \"pname\": \"P\", \"user_subtime\": \"2026-12-01 10:").append(i).append(":00\"}");
        }
        answer(SOLVED_URL, "{\"status\": \"success\", \"result\": {\"Easy\": {" + problems + "}}}");

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).hasSize(20);
        assertThat(solves.get(0).slug()).isEqualTo("p39");
    }

    @Test
    void unknownOrPrivateUserIsNotFound() {
        server.expect(requestTo(SOLVED_URL)).andRespond(withStatus(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"status\": \"failed\", \"message\": \"Please send valid User Details\", \"result\": {}}"));
        expectNotFound();

        server.reset();
        answer(SOLVED_URL, "{\"status\": \"failed\", \"message\": \"This profile is private\", \"result\": {}}");
        expectNotFound();
    }

    @Test
    void blockedOrBrokenAnswersAreNotResponding() {
        for (int status : List.of(403, 429, 500, 503)) {
            server.reset();
            server.expect(requestTo(SOLVED_URL)).andRespond(withStatus(HttpStatusCode.valueOf(status)));
            expectNotResponding();
        }
        server.reset();
        answer(SOLVED_URL, "<html>Maintenance</html>");
        expectNotResponding();
    }

    @Test
    void readsProblemDetails() {
        answer(DETAILS_URL, """
                {"results": {
                  "problem_question": "<p>Find two numbers. 1 &le; n &le; 10<sup>5</sup></p>",
                  "difficulty": "Easy",
                  "tags": {"company_tags": [], "topic_tags": ["Arrays", "Hash"]}
                }}
                """);

        ProblemDetailsDto details = client.fetchDetails(twoSum());

        assertThat(details.statement()).isEqualTo("Find two numbers. 1 ≤ n ≤ 10^5");
        assertThat(details.difficulty()).isEqualTo("Easy");
        assertThat(details.topics()).containsExactly("Arrays", "Hash");
    }

    @Test
    void missingProblemPageHasNoStatement() {
        server.expect(requestTo(DETAILS_URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.fetchDetails(twoSum()).statement()).isEmpty();
    }

    private void answer(String url, String body) {
        server.expect(requestTo(url)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private void expectNotFound() {
        ResourceNotFoundException error = assertThrows(
                ResourceNotFoundException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("We could not open this GeeksforGeeks profile."
                + " Check the link and make sure your profile is public.");
    }

    private void expectNotResponding() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("GeeksforGeeks is not responding right now. Please try again later.");
    }

    private SolvedProblem twoSum() {
        SolvedProblem problem = new SolvedProblem();
        problem.setSlug("two-sum");
        return problem;
    }
}

package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.client.CodeforcesClient;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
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
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests CodeforcesClient with a fake Codeforces server, so no real request is made. */
class CodeforcesClientTest {

    private static final String URL = "https://codeforces.com/api/user.status?handle=asha&from=1&count=100";

    private MockRestServiceServer server;
    private CodeforcesClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CodeforcesClient(builder.build(), new ObjectMapper());
    }

    @Test
    void keepsOnlyAcceptedProblems() {
        answer("""
                {"status": "OK", "result": [
                  {"creationTimeSeconds": 1798655460, "verdict": "OK", "problem":
                    {"contestId": 1520, "index": "D", "name": "Same Differences", "rating": 1200,
                     "tags": ["data structures", "hashing"]}},
                  {"creationTimeSeconds": 1798655400, "verdict": "WRONG_ANSWER", "problem":
                    {"contestId": 4, "index": "A", "name": "Watermelon", "rating": 800, "tags": ["math"]}},
                  {"creationTimeSeconds": 1798655300, "problem":
                    {"contestId": 5, "index": "A", "name": "Still In Queue", "tags": []}}
                ]}
                """);

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).containsExactly(new RecentSolveDto("1520D", "Same Differences",
                "https://codeforces.com/contest/1520/problem/D", "1200",
                Instant.ofEpochSecond(1798655460), List.of("data structures", "hashing")));
    }

    @Test
    void newProblemsHaveNoRatingAndTheGymHasItsOwnLinks() {
        answer("""
                {"status": "OK", "result": [
                  {"creationTimeSeconds": 1798655460, "verdict": "OK", "problem":
                    {"contestId": 102001, "index": "B1", "name": "Gym Problem", "tags": []}},
                  {"creationTimeSeconds": 1798655400, "verdict": "OK", "problem":
                    {"problemsetName": "acmsguru", "index": "100", "name": "No Contest", "tags": []}}
                ]}
                """);

        List<RecentSolveDto> solves = client.fetchRecentSolves("asha");

        assertThat(solves).hasSize(1);
        assertThat(solves.get(0).slug()).isEqualTo("102001B1");
        assertThat(solves.get(0).url()).isEqualTo("https://codeforces.com/gym/102001/problem/B1");
        assertThat(solves.get(0).difficulty()).isNull();
    }

    @Test
    void thereIsNeverAProblemStatement() {
        assertThat(client.fetchDetails(new SolvedProblem()).statement()).isEmpty();
    }

    @Test
    void unknownUserIsNotFound() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST).body(
                "{\"status\":\"FAILED\",\"comment\":\"handle: User with handle asha not found\"}"));

        ResourceNotFoundException error = assertThrows(
                ResourceNotFoundException.class, () -> client.fetchRecentSolves("asha"));

        assertThat(error).hasMessage("We could not open this Codeforces profile."
                + " Check the link and make sure your profile is public.");
    }

    @Test
    void userWithoutSubmissionsHasAnEmptyList() {
        answer("{\"status\": \"OK\", \"result\": []}");

        assertThat(client.fetchRecentSolves("asha")).isEmpty();
    }

    @Test
    void blockedOrBrokenAnswersAreNotResponding() {
        for (int status : List.of(400, 403, 429, 500, 503)) {
            server.reset();
            server.expect(requestTo(URL)).andRespond(withStatus(HttpStatusCode.valueOf(status))
                    .body("{\"status\":\"FAILED\",\"comment\":\"Call limit exceeded\"}"));
            expectNotResponding();
        }
        for (String body : List.of("<html>Just a moment...</html>", "", "{\"status\": \"FAILED\"}")) {
            server.reset();
            answer(body);
            expectNotResponding();
        }
    }

    private void answer(String body) {
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private void expectNotResponding() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> client.fetchRecentSolves("asha"));
        assertThat(error).hasMessage("Codeforces is not responding right now. Please try again later.");
    }
}

package com.notepersona.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Reads public data from Codeforces. It gives us the title, rating and tags, but no problem statement. */
@Component
public class CodeforcesClient implements PlatformClient {

    private static final String STATUS_URL =
            "https://codeforces.com/api/user.status?handle={username}&from=1&count=100";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public CodeforcesClient(RestClient platformRestClient, ObjectMapper objectMapper) {
        this.restClient = platformRestClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Platform getPlatform() {
        return Platform.CODEFORCES;
    }

    @Override
    public List<RecentSolveDto> fetchRecentSolves(String username) {
        JsonNode answer = loadSubmissions(username);
        if (!answer.has("result")) {
            throw notResponding(new IllegalStateException("unexpected answer"));
        }

        List<RecentSolveDto> solves = new ArrayList<>();
        for (JsonNode submission : answer.path("result")) {
            boolean isAccepted = submission.path("verdict").asText().equals("OK");
            if (isAccepted && submission.path("problem").has("contestId")) {
                solves.add(toSolve(submission));
            }
        }
        return solves;
    }

    /** Everything we can know is already saved from the list of solved problems. */
    @Override
    public ProblemDetailsDto fetchDetails(SolvedProblem problem) {
        return new ProblemDetailsDto(null, "", null, List.of());
    }

    private RecentSolveDto toSolve(JsonNode submission) {
        JsonNode problem = submission.path("problem");
        String contestId = problem.path("contestId").asText();
        String index = problem.path("index").asText();
        // Contests with a big number are in the "gym", which has its own links
        String area = problem.path("contestId").asInt() >= 100_000 ? "gym" : "contest";

        List<String> topics = new ArrayList<>();
        for (JsonNode tag : problem.path("tags")) {
            topics.add(tag.asText());
        }
        return new RecentSolveDto(
                contestId + index, // for example 1520A
                problem.path("name").asText(),
                "https://codeforces.com/" + area + "/" + contestId + "/problem/" + index,
                problem.path("rating").asText(null),
                Instant.ofEpochSecond(submission.path("creationTimeSeconds").asLong()),
                topics
        );
    }

    private JsonNode loadSubmissions(String username) {
        try {
            return objectMapper.readTree(restClient.get().uri(STATUS_URL, username).retrieve().body(String.class));
        } catch (HttpClientErrorException.BadRequest ex) {
            // Codeforces uses status 400 for an unknown user, and also for other problems
            if (ex.getResponseBodyAsString().contains("not found")) {
                throw profileNotFound();
            }
            throw notResponding(ex);
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }
}

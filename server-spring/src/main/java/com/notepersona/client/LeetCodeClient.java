package com.notepersona.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.mapper.HtmlMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads public data from LeetCode. All questions go to one GraphQL address. */
@Component
public class LeetCodeClient implements PlatformClient {

    private static final String GRAPHQL_URL = "https://leetcode.com/graphql";

    private static final String SOLVED_QUERY = """
            query ($username: String!) {
              matchedUser(username: $username) { username }
              recentAcSubmissionList(username: $username, limit: 20) { title titleSlug timestamp }
            }
            """;

    private static final String DETAILS_QUERY = """
            query ($slug: String!) {
              question(titleSlug: $slug) { difficulty content topicTags { name } }
            }
            """;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final HtmlMapper htmlMapper;

    public LeetCodeClient(RestClient platformRestClient, ObjectMapper objectMapper, HtmlMapper htmlMapper) {
        this.restClient = platformRestClient;
        this.objectMapper = objectMapper;
        this.htmlMapper = htmlMapper;
    }

    @Override
    public Platform getPlatform() {
        return Platform.LEETCODE;
    }

    @Override
    public List<RecentSolveDto> fetchRecentSolves(String username) {
        JsonNode data = askLeetCode(SOLVED_QUERY, Map.of("username", username));
        if (!data.has("matchedUser")) {
            throw notResponding(new IllegalStateException("unexpected answer"));
        }
        // LeetCode answers null if the user does not exist
        if (data.get("matchedUser").isNull()) {
            throw profileNotFound();
        }

        List<RecentSolveDto> solves = new ArrayList<>();
        for (JsonNode item : data.path("recentAcSubmissionList")) {
            String slug = item.path("titleSlug").asText();
            String url = "https://leetcode.com/problems/" + slug + "/";
            Instant solvedAt = Instant.ofEpochSecond(item.path("timestamp").asLong());
            solves.add(new RecentSolveDto(slug, item.path("title").asText(), url, null, solvedAt));
        }
        return solves;
    }

    @Override
    public ProblemDetailsDto fetchDetails(SolvedProblem problem) {
        JsonNode question = askLeetCode(DETAILS_QUERY, Map.of("slug", problem.getSlug())).path("question");

        List<String> topics = new ArrayList<>();
        for (JsonNode tag : question.path("topicTags")) {
            topics.add(tag.path("name").asText());
        }
        // The content is null for premium problems, so the statement is empty
        String statement = htmlMapper.toPlainText(question.path("content").asText(""));
        return new ProblemDetailsDto(null, statement, question.path("difficulty").asText(null), topics);
    }

    private JsonNode askLeetCode(String query, Map<String, String> variables) {
        try {
            String answer = restClient.post()
                    .uri(GRAPHQL_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("query", query, "variables", variables))
                    .retrieve()
                    .body(String.class);
            return objectMapper.readTree(answer).path("data");
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }
}

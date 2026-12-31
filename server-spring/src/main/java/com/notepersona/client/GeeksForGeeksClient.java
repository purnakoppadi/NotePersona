package com.notepersona.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.mapper.HtmlMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Reads public data from GeeksforGeeks. Its times are Indian time (IST). */
@Component
public class GeeksForGeeksClient implements PlatformClient {

    private static final String SOLVED_URL = "https://practiceapi.geeksforgeeks.org/api/v1/user/problems/submissions/";
    private static final String DETAILS_URL = "https://practiceapi.geeksforgeeks.org/api/v1/problems/{slug}/";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final HtmlMapper htmlMapper;

    public GeeksForGeeksClient(RestClient platformRestClient, ObjectMapper objectMapper, HtmlMapper htmlMapper) {
        this.restClient = platformRestClient;
        this.objectMapper = objectMapper;
        this.htmlMapper = htmlMapper;
    }

    @Override
    public Platform getPlatform() {
        return Platform.GEEKSFORGEEKS;
    }

    @Override
    public List<RecentSolveDto> fetchRecentSolves(String username) {
        JsonNode answer = loadSolvedProblems(username);
        if ("failed".equals(answer.path("status").asText())) {
            throw profileNotFound();
        }
        if (!answer.has("result")) {
            throw notResponding(new IllegalStateException("unexpected answer"));
        }

        // The result is grouped: difficulty -> problem id -> problem
        List<RecentSolveDto> solves = new ArrayList<>();
        for (Map.Entry<String, JsonNode> group : answer.path("result").properties()) {
            for (JsonNode problem : group.getValue()) {
                addSolve(solves, problem, group.getKey());
            }
        }
        solves.sort(Comparator.comparing(RecentSolveDto::solvedAt).reversed());
        return solves.subList(0, Math.min(solves.size(), MAX_SOLVES));
    }

    @Override
    public ProblemDetailsDto fetchDetails(SolvedProblem problem) {
        JsonNode results = loadDetails(problem.getSlug()).path("results");

        List<String> topics = new ArrayList<>();
        for (JsonNode topic : results.path("tags").path("topic_tags")) {
            topics.add(topic.asText());
        }
        String statement = htmlMapper.toPlainText(results.path("problem_question").asText(""));
        return new ProblemDetailsDto(null, statement, results.path("difficulty").asText(null), topics);
    }

    private void addSolve(List<RecentSolveDto> solves, JsonNode problem, String difficulty) {
        Instant solvedAt = parseTime(problem.path("user_subtime").asText());
        if (solvedAt == null) {
            return;
        }
        String slug = problem.path("slug").asText();
        String url = "https://www.geeksforgeeks.org/problems/" + slug + "/1";
        solves.add(new RecentSolveDto(slug, problem.path("pname").asText(), url, difficulty, solvedAt));
    }

    private Instant parseTime(String text) {
        try {
            return LocalDateTime.parse(text, TIME_FORMAT).atZone(IndiaTime.ZONE).toInstant();
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private JsonNode loadSolvedProblems(String username) {
        Map<String, String> body = Map.of("handle", username, "requestType", "", "year", "", "month", "");
        try {
            String answer = restClient.post()
                    .uri(SOLVED_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            return objectMapper.readTree(answer);
        } catch (HttpClientErrorException.NotAcceptable | HttpClientErrorException.NotFound ex) {
            throw profileNotFound(); // GeeksforGeeks answers 406 for an unknown user
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }

    private JsonNode loadDetails(String slug) {
        try {
            return objectMapper.readTree(restClient.get().uri(DETAILS_URL, slug).retrieve().body(String.class));
        } catch (HttpClientErrorException.NotFound ex) {
            return objectMapper.missingNode(); // no page for this problem, so there is no statement
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }
}

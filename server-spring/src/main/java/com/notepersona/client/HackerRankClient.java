package com.notepersona.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.mapper.HtmlMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Reads public data from HackerRank. Only algorithms and data structures are used, not SQL and other topics. */
@Component
public class HackerRankClient implements PlatformClient {

    private static final String SOLVED_URL =
            "https://www.hackerrank.com/rest/hackers/{username}/recent_challenges?limit=20&response_version=v2";
    private static final String DETAILS_URL = "https://www.hackerrank.com/rest/contests/master/challenges/{slug}";
    private static final List<String> DSA_TRACKS = List.of("algorithms", "data-structures");

    /** Problems that are not DSA. We remember them, so we do not ask HackerRank for them again every hour. */
    private final Set<String> skippedSlugs = ConcurrentHashMap.newKeySet();

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final HtmlMapper htmlMapper;

    public HackerRankClient(RestClient platformRestClient, ObjectMapper objectMapper, HtmlMapper htmlMapper) {
        this.restClient = platformRestClient;
        this.objectMapper = objectMapper;
        this.htmlMapper = htmlMapper;
    }

    @Override
    public Platform getPlatform() {
        return Platform.HACKERRANK;
    }

    @Override
    public List<RecentSolveDto> fetchRecentSolves(String username) {
        JsonNode answer = loadRecentChallenges(username);
        if (!answer.has("models")) {
            throw notResponding(new IllegalStateException("unexpected answer"));
        }

        List<RecentSolveDto> solves = new ArrayList<>();
        for (JsonNode item : answer.path("models")) {
            Instant solvedAt = parseTime(item.path("created_at").asText());
            // "master" is the normal practice area, everything else is a contest
            if (item.path("con_slug").asText().equals("master") && solvedAt != null) {
                String slug = item.path("ch_slug").asText();
                String url = "https://www.hackerrank.com/challenges/" + slug + "/problem";
                solves.add(new RecentSolveDto(slug, item.path("name").asText(), url, null, solvedAt));
            }
        }
        return solves;
    }

    /** The list of solved problems does not show the topic, so we have to look at the problem itself. */
    @Override
    public boolean isDsaProblem(String slug) {
        if (skippedSlugs.contains(slug)) {
            return false;
        }
        String track = loadChallenge(slug).path("track").path("track_slug").asText();
        boolean isDsa = DSA_TRACKS.contains(track);
        // Without a track the answer was not complete, so we ask again at the next sync
        if (!isDsa && !track.isEmpty()) {
            skippedSlugs.add(slug);
        }
        return isDsa;
    }

    @Override
    public ProblemDetailsDto fetchDetails(SolvedProblem problem) {
        JsonNode challenge = loadChallenge(problem.getSlug());

        List<String> topics = new ArrayList<>();
        if (challenge.path("track").has("name")) {
            topics.add(challenge.path("track").path("name").asText());
        }
        String statement = htmlMapper.toPlainText(challenge.path("problem_statement").asText(""));
        return new ProblemDetailsDto(null, statement, challenge.path("difficulty_name").asText(null), topics);
    }

    private Instant parseTime(String text) {
        try {
            return OffsetDateTime.parse(text).toInstant();
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private JsonNode loadRecentChallenges(String username) {
        try {
            return objectMapper.readTree(restClient.get().uri(SOLVED_URL, username).retrieve().body(String.class));
        } catch (HttpClientErrorException.NotFound ex) {
            throw profileNotFound();
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }

    private JsonNode loadChallenge(String slug) {
        try {
            String answer = restClient.get().uri(DETAILS_URL, slug).retrieve().body(String.class);
            return objectMapper.readTree(answer).path("model");
        } catch (HttpClientErrorException.NotFound ex) {
            return objectMapper.missingNode(); // no page for this problem, so there is no statement
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }
}

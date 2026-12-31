package com.notepersona.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.IndiaTime;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.mapper.HtmlMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads public data from CodeChef. The solved problems come as an HTML table, in Indian time (IST). */
@Component
public class CodeChefClient implements PlatformClient {

    private static final String WEBSITE = "https://www.codechef.com";
    private static final String RECENT_URL = WEBSITE + "/recent/user?page={page}&user_handle={username}";
    private static final String PROFILE_URL = WEBSITE + "/users/{username}";
    private static final String DETAILS_URL = WEBSITE + "/api/contests/{contest}/problems/{code}";
    /** The contest code of problems that do not belong to a contest. */
    private static final String PRACTICE = "PRACTICE";
    private static final int MAX_PAGES = 3;

    /** For example "01:52 AM 06/08/24". */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a dd/MM/yy", Locale.ENGLISH);
    /** For example "5 min ago" or "2 hours ago". */
    private static final Pattern TIME_AGO = Pattern.compile("(\\d+) (sec|min|hour|day)\\w* ago");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final HtmlMapper htmlMapper;

    public CodeChefClient(RestClient platformRestClient, ObjectMapper objectMapper, HtmlMapper htmlMapper) {
        this.restClient = platformRestClient;
        this.objectMapper = objectMapper;
        this.htmlMapper = htmlMapper;
    }

    @Override
    public Platform getPlatform() {
        return Platform.CODECHEF;
    }

    @Override
    public List<RecentSolveDto> fetchRecentSolves(String username) {
        List<RecentSolveDto> solves = new ArrayList<>();
        int lastPage = 0;
        for (int page = 0; page <= lastPage && page < MAX_PAGES && solves.size() < MAX_SOLVES; page++) {
            JsonNode answer = getJson(RECENT_URL, page, username);
            if (!answer.has("content")) {
                throw notResponding(new IllegalStateException("unexpected answer"));
            }
            lastPage = answer.path("max_page").asInt() - 1;

            Elements rows = Jsoup.parse(answer.path("content").asText(), WEBSITE).select("tbody tr:has(a)");
            if (page == 0 && rows.isEmpty()) {
                checkProfileExists(username);
            }
            for (Element row : rows) {
                addIfAccepted(solves, row);
            }
        }
        return solves.subList(0, Math.min(solves.size(), MAX_SOLVES));
    }

    @Override
    public ProblemDetailsDto fetchDetails(SolvedProblem problem) {
        String contest = readContest(problem.getUrl());
        JsonNode answer = loadDetails(contest, problem.getSlug());
        if (joinParts(answer).isEmpty() && !contest.equals(PRACTICE)) {
            answer = loadDetails(PRACTICE, problem.getSlug());
        }

        List<String> topics = new ArrayList<>();
        for (JsonNode tag : answer.path("user_tags")) {
            // CodeChef sometimes adds the name of the author to the tags
            if (!tag.asText().equals(answer.path("problem_author").asText())) {
                topics.add(tag.asText());
            }
        }
        int rating = answer.path("difficulty_rating").asInt();
        String difficulty = rating > 0 ? String.valueOf(rating) : null;
        return new ProblemDetailsDto(answer.path("problem_name").asText(null), joinParts(answer), difficulty, topics);
    }

    /** "/START271D/problems/DBLSCAN" belongs to the contest START271D, and "/problems/FLOW001" to no contest. */
    private String readContest(String problemUrl) {
        String[] parts = URI.create(problemUrl).getPath().split("/");
        return parts.length == 4 ? parts[1] : PRACTICE;
    }

    /** The answer is empty if CodeChef does not show the problem. Then the note is written from the title. */
    private JsonNode loadDetails(String contest, String code) {
        try {
            return getJson(DETAILS_URL, contest, code);
        } catch (ExternalServiceException ex) {
            return objectMapper.missingNode(); // the reason is already in the log
        }
    }

    /** The cells of a row are: time, problem, result, language, solution. */
    private void addIfAccepted(List<RecentSolveDto> solves, Element row) {
        Elements cells = row.select("td");
        if (cells.size() < 3 || !cells.get(2).select("span").attr("title").equals("accepted")) {
            return;
        }
        Instant solvedAt = parseTime(cells.get(0).text());
        String link = cells.get(1).select("a").attr("abs:href"); // the full link, with https://
        String code = link.substring(link.lastIndexOf('/') + 1);
        if (solvedAt != null && !code.isEmpty()) {
            solves.add(new RecentSolveDto(code, code, link, null, solvedAt));
        }
    }

    /** Returns null if the time cannot be read. */
    private Instant parseTime(String text) {
        Matcher timeAgo = TIME_AGO.matcher(text);
        if (timeAgo.find()) {
            long amount = Long.parseLong(timeAgo.group(1));
            return switch (timeAgo.group(2)) {
                case "sec" -> Instant.now().minus(amount, ChronoUnit.SECONDS);
                case "min" -> Instant.now().minus(amount, ChronoUnit.MINUTES);
                case "hour" -> Instant.now().minus(amount, ChronoUnit.HOURS);
                default -> Instant.now().minus(amount, ChronoUnit.DAYS);
            };
        }
        try {
            return LocalDateTime.parse(text, TIME_FORMAT).atZone(IndiaTime.ZONE).toInstant();
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /** Puts the four parts of a problem into one text. It is empty if there is no statement. */
    private String joinParts(JsonNode answer) {
        JsonNode parts = answer.path("problemComponents");
        if (parts.path("statement").asText("").isBlank()) {
            return "";
        }
        return toText(parts, "statement")
                + "\n\nInput:\n" + toText(parts, "inputFormat")
                + "\n\nOutput:\n" + toText(parts, "outputFormat")
                + "\n\nConstraints:\n" + toText(parts, "constraints");
    }

    private String toText(JsonNode parts, String name) {
        return htmlMapper.toPlainText(parts.path(name).asText(""));
    }

    /** An unknown user has the same empty list as a user without activity, but the profile page redirects. */
    private void checkProfileExists(String username) {
        HttpStatusCode status;
        try {
            status = restClient.get().uri(PROFILE_URL, username).retrieve().toBodilessEntity().getStatusCode();
        } catch (HttpClientErrorException.NotFound ex) {
            throw profileNotFound();
        } catch (Exception ex) {
            throw notResponding(ex);
        }
        if (status.is3xxRedirection()) {
            throw profileNotFound();
        }
    }

    private JsonNode getJson(String url, Object... values) {
        try {
            return objectMapper.readTree(restClient.get().uri(url, values).retrieve().body(String.class));
        } catch (HttpClientErrorException.NotFound ex) {
            return objectMapper.missingNode(); // no page for this problem, so there is no statement
        } catch (Exception ex) {
            throw notResponding(ex);
        }
    }
}

package com.notepersona.dto;

import java.time.Instant;
import java.util.List;

/** One solved problem, as a platform client reads it. The difficulty can be null and the topics can be empty. */
public record RecentSolveDto(
    String slug,
    String title,
    String url,
    String difficulty,
    Instant solvedAt,
    List<String> topics
) {
    /** For platforms that show the topics only on the page of the problem. */
    public RecentSolveDto(String slug, String title, String url, String difficulty, Instant solvedAt) {
        this(slug, title, url, difficulty, solvedAt, List.of());
    }
}

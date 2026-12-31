package com.notepersona.dto;

import java.util.List;

/**
 * The text and topics of one problem, read from its platform.
 * The statement is empty if the platform does not show it. The title and difficulty can be null.
 */
public record ProblemDetailsDto(
    String title,
    String statement,
    String difficulty,
    List<String> topics
) {
}

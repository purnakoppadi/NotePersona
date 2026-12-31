package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The content of one study note, written by Gemini. It is stored as JSON in the notes table.
 * The last three fields are only used by old notes, so old notes still open.
 */
public record GeneratedNoteDto(
    String title,
    String category,
    @JsonProperty("pattern_or_topic")
    String patternOrTopic,
    @JsonProperty("problem_summary")
    String problemSummary,
    @JsonProperty("core_intuition")
    String coreIntuition,
    @JsonProperty("brute_force")
    ApproachDto bruteForce,
    @JsonProperty("better_approach")
    ApproachDto betterApproach,
    ApproachDto optimal,
    @JsonProperty("dry_run")
    String dryRun,
    @JsonProperty("edge_cases_or_traps")
    List<String> edgeCasesOrTraps,
    @JsonProperty("key_takeaways")
    List<String> keyTakeaways,
    @JsonProperty("mermaid_diagram")
    String mermaidDiagram,
    List<String> tags,

    @JsonProperty("key_formula_or_approach")
    String keyFormulaOrApproach,
    @JsonProperty("time_space_complexity")
    String timeSpaceComplexity,
    @JsonProperty("code_or_example")
    String codeOrExample
) {
    /** A new note is only complete if the brute force and the optimal solution have code. */
    public boolean hasRequiredCode() {
        return ApproachDto.hasCode(bruteForce) && ApproachDto.hasCode(optimal);
    }

    /** A copy of this note with another problem summary. */
    public GeneratedNoteDto withProblemSummary(String newSummary) {
        return new GeneratedNoteDto(title, category, patternOrTopic, newSummary, coreIntuition,
                bruteForce, betterApproach, optimal, dryRun, edgeCasesOrTraps, keyTakeaways, mermaidDiagram, tags,
                keyFormulaOrApproach, timeSpaceComplexity, codeOrExample);
    }
}

package com.notepersona.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GeneratedNoteDto(
    String title,
    @JsonProperty("pattern_or_topic")
    String patternOrTopic,
    @JsonProperty("core_intuition")
    String coreIntuition,
    @JsonProperty("key_formula_or_approach")
    String keyFormulaOrApproach,
    @JsonProperty("edge_cases_or_traps")
    List<String> edgeCasesOrTraps,
    @JsonProperty("time_space_complexity")
    String timeSpaceComplexity,
    @JsonProperty("code_or_example")
    String codeOrExample,
    @JsonProperty("mermaid_diagram")
    String mermaidDiagram,
    List<String> tags
) {
}

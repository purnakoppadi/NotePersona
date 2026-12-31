package com.notepersona;

import com.notepersona.dto.ApproachDto;
import com.notepersona.dto.GeneratedNoteDto;

import java.util.List;

/** Sample notes that several tests use: one in the old format and one in the new format. */
class TestNotes {

    /** Saved before brute force, optimal and categories existed. */
    static final String OLD_NOTE_JSON = """
            {
              "title": "Next Greater Element",
              "pattern_or_topic": "Monotonic Stack",
              "core_intuition": "Keep a decreasing stack.",
              "key_formula_or_approach": "Pop while the new element is greater.",
              "edge_cases_or_traps": ["Decreasing array"],
              "time_space_complexity": "O(N) time, O(N) space",
              "code_or_example": "int[] nextGreater(int[] a) { return a; }",
              "mermaid_diagram": "",
              "tags": ["arrays"]
            }
            """;

    static GeneratedNoteDto fullNote(String title, String category, List<String> tags) {
        return new GeneratedNoteDto(
                title,
                category,
                "Sample Pattern",
                "Problem summary",
                "Core intuition",
                approach("Two loops", "O(N^2)"),
                null,
                approach("One pass", "O(N)"),
                "Dry run",
                List.of("Edge case"),
                List.of("Takeaway"),
                "",
                tags,
                null, null, null // old fields
        );
    }

    static ApproachDto approach(String name, String timeComplexity) {
        return new ApproachDto(
                name,
                "Idea",
                List.of("Step one", "Step two"),
                "int solve() {\n    return 0;\n}",
                timeComplexity,
                "O(1)",
                "Explanation"
        );
    }
}

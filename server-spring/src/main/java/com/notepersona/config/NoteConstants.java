package com.notepersona.config;

import com.notepersona.exception.BadRequestException;

import java.util.List;
import java.util.Map;

/**
 * Fixed values for notes: the subject, the styles, the languages and the categories.
 * It also checks that a value sent by the user or by Gemini is allowed.
 */
public final class NoteConstants {

    /** The app is DSA only. The subject column is NOT NULL, so every row is saved with this value. */
    public static final String SUBJECT = "DSA";
    public static final List<String> STYLES = List.of("cheat_sheet", "visual", "beginner", "exam_trap");
    public static final List<String> CODING_LANGUAGES = List.of("Java", "C++", "Python");

    /** The category for notes that do not fit in any other category. */
    public static final String OTHERS = "Others";
    public static final List<String> CATEGORIES = List.of(
            "Array", "String", "Hashing", "Two Pointers", "Sliding Window", "Binary Search", "Sorting",
            "Stack", "Queue", "Linked List", "Tree", "Heap", "Graph", "Recursion & Backtracking",
            "Greedy", "Dynamic Programming", "Trie", "Bit Manipulation", "Math", OTHERS
    );

    /**
     * Rows of {word, category}. They help to find the category of old notes.
     * The first match wins, so "binary search tree" must come before "binary search".
     */
    public static final String[][] CATEGORY_WORDS = {
            {"sliding window", "Sliding Window"},
            {"two pointer", "Two Pointers"},
            {"binary search tree", "Tree"},
            {"binary search", "Binary Search"},
            {"dynamic programming", "Dynamic Programming"},
            {"dp", "Dynamic Programming"},
            {"backtrack", "Recursion & Backtracking"},
            {"greedy", "Greedy"},
            {"priority queue", "Heap"},
            {"heap", "Heap"},
            {"trie", "Trie"},
            {"linked list", "Linked List"},
            {"stack", "Stack"},
            {"queue", "Queue"},
            {"deque", "Queue"},
            {"tree", "Tree"},
            {"graph", "Graph"},
            {"topological", "Graph"},
            {"union find", "Graph"},
            {"bfs", "Graph"},
            {"dfs", "Graph"},
            {"recurs", "Recursion & Backtracking"},
            {"bit", "Bit Manipulation"},
            {"hash", "Hashing"},
            {"sort", "Sorting"},
            {"string", "String"},
            {"array", "Array"},
            {"math", "Math"}
    };

    public static final Map<String, String> STYLE_DESCRIPTIONS = Map.of(
            "cheat_sheet", "Ultra-short, bullet points only, zero fluff, interview-revision ready.",
            "beginner", "Simple everyday English with a short analogy and gentle intuition.",
            "visual", "Step-by-step dry-run flow and include a valid Mermaid.js flowchart string in mermaid_diagram.",
            "exam_trap", "Highlight common mistakes, why naive approaches fail, and quick shortcuts."
    );

    private NoteConstants() {
    }

    public static String validateStyleOrDefault(String style, String fallback) {
        String candidate = (style == null || style.isBlank()) ? fallback : style;
        if (!STYLES.contains(candidate)) {
            throw new BadRequestException("style must be one of: " + String.join(", ", STYLES) + ".");
        }
        return candidate;
    }

    public static String validateLanguageOrDefault(String language, String fallback) {
        String candidate = (language == null || language.isBlank()) ? fallback : language;
        if (!CODING_LANGUAGES.contains(candidate)) {
            throw new BadRequestException(
                    "coding_language must be one of: " + String.join(", ", CODING_LANGUAGES) + "."
            );
        }
        return candidate;
    }

    /** Used for the category that Gemini wrote: an unknown category becomes "Others". */
    public static String categoryOrOthers(String category) {
        if (category == null || !CATEGORIES.contains(category)) {
            return OTHERS;
        }
        return category;
    }

    /** Used for the category that the user chose: an unknown category is an error. */
    public static String validateCategory(String category) {
        if (category == null || !CATEGORIES.contains(category)) {
            throw new BadRequestException("category must be one of: " + String.join(", ", CATEGORIES) + ".");
        }
        return category;
    }
}

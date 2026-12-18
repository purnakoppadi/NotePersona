package com.notepersona.config;

import com.notepersona.exception.BadRequestException;

import java.util.List;
import java.util.Map;

public final class NoteConstants {

    public static final List<String> SUBJECTS = List.of("DSA", "Aptitude", "Core CS");
    public static final List<String> STYLES = List.of("cheat_sheet", "visual", "beginner", "exam_trap");
    public static final List<String> CODING_LANGUAGES = List.of("Java", "C++", "Python");

    public static final Map<String, String> STYLE_DESCRIPTIONS = Map.of(
            "cheat_sheet", "Ultra-short, bullet points only, zero fluff, interview-revision ready.",
            "beginner", "Simple everyday English with a short analogy and gentle intuition.",
            "visual", "Step-by-step dry-run flow and include a valid Mermaid.js flowchart string in mermaid_diagram.",
            "exam_trap", "Highlight common mistakes, why naive approaches fail, and quick shortcuts."
    );

    private NoteConstants() {
    }

    public static String validateSubject(String subject) {
        if (subject == null || !SUBJECTS.contains(subject)) {
            throw new BadRequestException("subject must be one of: " + String.join(", ", SUBJECTS) + ".");
        }
        return subject;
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
}

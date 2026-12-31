package com.notepersona.service;

import com.notepersona.config.NoteConstants;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Writes the prompt texts that we send to Gemini. */
@Component
public class PromptBuilder {

    public PromptPair buildNotePrompt(
            String rawInput,
            String style,
            String codingLanguage,
            String customInstructions,
            boolean hasMedia
    ) {
        String resolvedLang = (codingLanguage == null || codingLanguage.isBlank()) ? "Java" : codingLanguage.trim();
        String styleDesc = NoteConstants.STYLE_DESCRIPTIONS.getOrDefault(style, "");

        List<String> rules = new ArrayList<>();
        rules.add("You are NotePersona, an expert DSA & coding-interview study coach.");
        rules.add("Transform messy raw input (and any attached screenshot/scribble image) into a clean, accurate, detailed JSON study note matching the response schema.");
        rules.add("Selected Style (" + style + "): " + styleDesc);
        rules.add("The style changes only the wording. Every style needs all fields, with full code for brute_force and optimal.");
        rules.add("Preferred Coding Language: " + resolvedLang + ".");
        rules.add(buildApproachRules(resolvedLang));
        rules.add(buildTextRules());
        rules.add(buildCategoryRule());
        rules.add(buildMermaidRule(style));
        rules.add(buildCustomRule(customInstructions));
        rules.add("Never leave out a required field, even if the custom instructions ask for a shorter note. Be factually accurate, and never invent complexity bounds.");

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate a structured \"").append(style)
                .append("\" DSA study note (coding_language: ").append(resolvedLang).append(").\n");
        appendMediaAndInput(userPrompt, rawInput, hasMedia);

        return new PromptPair(String.join("\n", rules), userPrompt.toString());
    }

    public PromptPair buildStyleClonePrompt(String sampleNote) {
        String systemInstruction = String.join("\n",
                "You are NotePersona, an expert learning-style analyst.",
                "Analyze the student-written sample DSA study note to infer their exact personal formatting preferences: tone, brevity, bullet/numbering habits, use of analogies vs equations, code comment density, and ordering of sections.",
                "Output ONLY 2 to 4 crisp, actionable lines of style instructions written in imperative form (e.g., \"Start with a 1-line intuition before formulas.\", \"Use numbered steps and short inline comments.\"). Do not quote the sample content or add intro/outro chatter."
        );

        String userPrompt = "Analyze this DSA sample note and extract concise custom formatting instructions:\n\n"
                + "--- SAMPLE NOTE ---\n"
                + sampleNote.trim()
                + "\n--- END SAMPLE NOTE ---";

        return new PromptPair(systemInstruction, userPrompt);
    }

    /** Rules for the solutions, from the simplest one to the best one. */
    private String buildApproachRules(String language) {
        return """
                brute_force: the simplest correct solution. The explanation gives the reason for both complexities and says why it is slow.
                better_approach: a useful solution between brute force and optimal. Return null if there is no useful one.
                optimal: the best known solution. The explanation gives the reason for both complexities and says why it works.
                brute_force and optimal are always required. If the simplest solution is already optimal, use it in both and say so.
                steps: short and clear steps in the right order, without numbers at the start.
                code: the complete working %s solution, never pseudocode and never "...". Use real newline characters (\\n) and 4-space indentation. NEVER return code on a single line and NEVER add markdown code fences.
                time_complexity and space_complexity: only the Big-O, e.g. O(N).""".formatted(language);
    }

    /** Rules for the text fields around the solutions. */
    private String buildTextRules() {
        return """
                pattern_or_topic: the exact algorithmic pattern (e.g., Monotonic Stack, Sliding Window, Two Pointers).
                problem_summary: 2-3 simple sentences that say what is given, what to return and the important limits.
                core_intuition: put each point on its own line (\\n).
                dry_run: trace the optimal code on one small example. Show the important variables after every step, one step per line (\\n), and end with the result.
                edge_cases_or_traps: concrete edge cases and common mistakes.
                key_takeaways: 2-4 short points to remember before an interview.""";
    }

    private String buildCategoryRule() {
        return "category: choose exactly one from this list: " + String.join(", ", NoteConstants.CATEGORIES) + "."
                + " Choose the main technique or data structure used in the OPTIMAL solution."
                + " Example: Next Greater Element -> Stack. Put all other topics in tags.";
    }

    private String buildMermaidRule(String style) {
        return "visual".equals(style)
                ? "REQUIRED for visual style: populate mermaid_diagram with a valid Mermaid.js flowchart (e.g. \"flowchart TD\\n  A[Start] --> B[Step]\") illustrating the dry-run or state flow."
                : "Set mermaid_diagram to an empty string \"\" unless style is \"visual\".";
    }

    private String buildCustomRule(String customInstructions) {
        return (customInstructions != null && !customInstructions.isBlank())
                ? "Custom User Instructions (follow closely): " + customInstructions.trim()
                : "No extra custom instructions provided.";
    }

    private void appendMediaAndInput(StringBuilder userPrompt, String rawInput, boolean hasMedia) {
        if (hasMedia) {
            userPrompt.append("An image (screenshot, whiteboard, or handwritten scribble) is attached. Read all visible text, diagrams, constraints, and equations from it carefully.\n");
        }
        String inputText = (rawInput != null && !rawInput.isBlank())
                ? rawInput.trim()
                : "No extra text typed — extract the problem/concept directly from the attached image.";
        userPrompt.append("\n--- RAW INPUT ---\n")
                .append(inputText)
                .append("\n--- END RAW INPUT ---");
    }

    /** The two texts of one prompt: the rules for Gemini and the question of the user. */
    public record PromptPair(String systemInstruction, String userPrompt) {
    }
}

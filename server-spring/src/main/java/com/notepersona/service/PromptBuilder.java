package com.notepersona.service;

import com.notepersona.config.NoteConstants;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PromptBuilder {

    public PromptPair buildNotePrompt(
            String rawInput,
            String subject,
            String style,
            String codingLanguage,
            String customInstructions,
            boolean hasMedia
    ) {
        return buildNotePrompt(rawInput, subject, style, codingLanguage, null, customInstructions, hasMedia);
    }

    public PromptPair buildNotePrompt(
            String rawInput,
            String subject,
            String style,
            String codingLanguage,
            String topic,
            String customInstructions,
            boolean hasMedia
    ) {
        return switch (subject) {
            case "DSA" -> buildDsaPrompt(rawInput, style, codingLanguage, customInstructions, hasMedia);
            case "Aptitude" -> buildAptitudePrompt(rawInput, style, topic, customInstructions, hasMedia);
            case "Core CS" -> buildCoreCsPrompt(rawInput, style, topic, customInstructions, hasMedia);
            default -> buildCoreCsPrompt(rawInput, style, topic, customInstructions, hasMedia);
        };
    }

    private PromptPair buildDsaPrompt(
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
        rules.add("Transform messy raw input (and any attached screenshot/scribble image) into a clean, accurate, structured JSON study note matching the response schema.");
        rules.add("Target Subject: DSA.");
        rules.add("Selected Style (" + style + "): " + styleDesc);
        rules.add("Preferred Coding Language: " + resolvedLang + ".");
        rules.add("DSA Rules: Identify the exact underlying algorithmic pattern in pattern_or_topic (e.g., Sliding Window, Two Pointers, Binary Search, DP, Graph).");
        rules.add("Write clean, idiomatic, multi-line indented code in " + resolvedLang + " inside code_or_example using real newline characters (\\n) and 2-space or 4-space indentation. NEVER return code on a single minified line.");
        rules.add("Provide accurate Big-O Time and Space complexity bounds in time_space_complexity (e.g., O(N) time, O(1) space), and list concrete edge cases/pitfalls in edge_cases_or_traps.");
        rules.add("Formatting rule for core_intuition and key_formula_or_approach: When listing multiple bullet points or steps, place each point on its own newline (\\n).");
        rules.add(buildMermaidRule(style));
        rules.add(buildCustomRule(customInstructions));
        rules.add("Be concise, factually accurate, and never invent complexity bounds.");

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate a structured \"").append(style)
                .append("\" DSA study note (coding_language: ").append(resolvedLang).append(").\n");
        appendMediaAndInput(userPrompt, rawInput, hasMedia);

        return new PromptPair(String.join("\n", rules), userPrompt.toString());
    }

    private PromptPair buildAptitudePrompt(
            String rawInput,
            String style,
            String topic,
            String customInstructions,
            boolean hasMedia
    ) {
        String styleDesc = NoteConstants.STYLE_DESCRIPTIONS.getOrDefault(style, "");

        List<String> rules = new ArrayList<>();
        rules.add("You are NotePersona, an expert quantitative aptitude and logical reasoning placement coach.");
        rules.add("Transform the problem statement or rough notes (and any attached image) into a crisp, structured JSON study note matching the response schema.");
        rules.add("Target Subject: Aptitude.");
        if (topic != null && !topic.isBlank()) {
            rules.add("Aptitude Topic / Category: " + topic.trim() + ".");
        }
        rules.add("Selected Style (" + style + "): " + styleDesc);
        rules.add("STRICT RULE: This is a quantitative/logical Aptitude question. NEVER write Java, Python, C++, or any programming code in code_or_example. Put ONLY a clean, step-by-step mathematical solved example using plain arithmetic and formulas. Set time_space_complexity to \"N/A\".");
        rules.add("Focus key_formula_or_approach on the fastest ratio/percentage/shortcut trick and highlight common exam traps (like unit conversion mistakes) in edge_cases_or_traps.");
        rules.add("Formatting rule for core_intuition, key_formula_or_approach, and code_or_example: Place each step on its own newline (\\n) for easy reading.");
        rules.add(buildMermaidRule(style));
        rules.add(buildCustomRule(customInstructions));
        rules.add("Be concise and double-check all arithmetic.");

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate a structured \"").append(style).append("\" Aptitude study note");
        if (topic != null && !topic.isBlank()) {
            userPrompt.append(" for topic \"").append(topic.trim()).append("\"");
        }
        userPrompt.append(".\n");
        appendMediaAndInput(userPrompt, rawInput, hasMedia);

        return new PromptPair(String.join("\n", rules), userPrompt.toString());
    }

    private PromptPair buildCoreCsPrompt(
            String rawInput,
            String style,
            String topic,
            String customInstructions,
            boolean hasMedia
    ) {
        String styleDesc = NoteConstants.STYLE_DESCRIPTIONS.getOrDefault(style, "");

        List<String> rules = new ArrayList<>();
        rules.add("You are NotePersona, an expert Core Computer Science interview coach covering OS, DBMS, Computer Networks, and OOPs.");
        rules.add("Transform the raw concept notes (and any attached image) into a clean, structured JSON study note matching the response schema.");
        rules.add("Target Subject: Core CS.");
        if (topic != null && !topic.isBlank()) {
            rules.add("Core Subject Area: " + topic.trim() + ".");
        }
        rules.add("Selected Style (" + style + "): " + styleDesc);
        rules.add("STRICT RULE: This is a Core CS theory/interview question (OS, DBMS, CN, OOPs). Do NOT write unnecessary Java/Python/C++ boilerplate code unless the user explicitly asks for a code snippet. In code_or_example, provide a concise real-world analogy, key comparison table, protocol flow, or short SQL query (for DBMS only). Set time_space_complexity to \"N/A\" unless discussing an algorithm.");
        rules.add("Formatting rule for core_intuition, key_formula_or_approach, and code_or_example: Use clean newlines (\\n) between points or rows.");
        rules.add(buildMermaidRule(style));
        rules.add(buildCustomRule(customInstructions));
        rules.add("Be crisp, technically accurate, and interview-focused.");

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate a structured \"").append(style).append("\" Core CS study note");
        if (topic != null && !topic.isBlank()) {
            userPrompt.append(" for area \"").append(topic.trim()).append("\"");
        }
        userPrompt.append(".\n");
        appendMediaAndInput(userPrompt, rawInput, hasMedia);

        return new PromptPair(String.join("\n", rules), userPrompt.toString());
    }

    public PromptPair buildStyleClonePrompt(String subject, String sampleNote) {
        String systemInstruction = String.join("\n",
                "You are NotePersona, an expert learning-style analyst.",
                "Analyze the student-written sample study note to infer their exact personal formatting preferences: tone, brevity, bullet/numbering habits, use of analogies vs equations, code comment density, and ordering of sections.",
                "Subject context: " + subject + ".",
                "Output ONLY 2 to 4 crisp, actionable lines of style instructions written in imperative form (e.g., \"Start with a 1-line intuition before formulas.\", \"Use numbered steps and short inline comments.\"). Do not quote the sample content or add intro/outro chatter."
        );

        String userPrompt = "Analyze this " + subject + " sample note and extract concise custom formatting instructions:\n\n"
                + "--- SAMPLE NOTE ---\n"
                + sampleNote.trim()
                + "\n--- END SAMPLE NOTE ---";

        return new PromptPair(systemInstruction, userPrompt);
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

    public record PromptPair(String systemInstruction, String userPrompt) {
    }
}

package com.notepersona.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.AppProperties;
import com.notepersona.config.NoteConstants;
import com.notepersona.dto.ApproachDto;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.exception.ExternalServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Sends prompts to the Google Gemini API and turns the JSON answers into Java objects. */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final RestClient restClient;
    private final AppProperties properties;
    private final PromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;

    public GeminiService(
            RestClient.Builder restClientBuilder,
            AppProperties properties,
            PromptBuilder promptBuilder,
            ObjectMapper objectMapper
    ) {
        this.properties = properties;
        this.promptBuilder = promptBuilder;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder
                .baseUrl(properties.getGemini().getBaseUrl())
                .build();
    }

    /** Asks Gemini to write one study note. The image is optional, so it can be null. */
    public GeneratedNoteResult generateStructuredNote(
            String rawInput,
            String style,
            String codingLanguage,
            String customInstructions,
            byte[] imageBytes,
            String imageMimeType
    ) {
        boolean hasImage = imageBytes != null && imageBytes.length > 0;
        PromptBuilder.PromptPair prompt = promptBuilder.buildNotePrompt(
                rawInput, style, codingLanguage, customInstructions, hasImage);

        List<Map<String, Object>> parts = new ArrayList<>();
        if (hasImage) {
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            parts.add(Map.of("inlineData", Map.of("mimeType", imageMimeType, "data", base64Image)));
        }
        parts.add(Map.of("text", prompt.userPrompt()));

        String answer = callGemini(buildRequestBody(prompt.systemInstruction(), parts, buildNoteSchema()));
        return new GeneratedNoteResult(getModelName(), parseGeneratedNote(answer, style));
    }

    /** Asks Gemini to describe the writing style of a sample note. */
    public StyleCloneResult cloneStyleFromSample(String sampleNote) {
        PromptBuilder.PromptPair prompt = promptBuilder.buildStyleClonePrompt(sampleNote);

        List<Map<String, Object>> parts = new ArrayList<>();
        parts.add(Map.of("text", prompt.userPrompt()));

        String answer = callGemini(buildRequestBody(prompt.systemInstruction(), parts, buildStyleCloneSchema()));
        return new StyleCloneResult(getModelName(), parseCustomInstructions(answer));
    }

    /** Builds the JSON body that the Gemini API expects. */
    private Map<String, Object> buildRequestBody(
            String systemInstruction,
            List<Map<String, Object>> parts,
            Map<String, Object> answerSchema
    ) {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))));
        requestBody.put("contents", List.of(Map.of("role", "user", "parts", parts)));
        requestBody.put("generationConfig", Map.of(
                "temperature", 0.3,
                "responseMimeType", "application/json",
                "responseSchema", answerSchema
        ));
        return requestBody;
    }

    /** Sends the request and returns the answer text. Every problem becomes an ExternalServiceException. */
    private String callGemini(Map<String, Object> requestBody) {
        if (!properties.getGemini().isConfigured()) {
            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE, "GEMINI_API_KEY is not configured on the server.");
        }

        String responseBody;
        try {
            responseBody = sendRequest(requestBody);
        } catch (RestClientResponseException ex) {
            // 429 (too many requests) and 503 (Gemini is busy) are passed on, so we know we can try again later
            int code = ex.getStatusCode().value();
            HttpStatus status = (code == 429 || code == 503) ? HttpStatus.valueOf(code) : HttpStatus.BAD_GATEWAY;
            throw new ExternalServiceException(status, "Gemini API request failed (" + code + ").");
        } catch (Exception ex) {
            // No answer at all, for example a timeout. The real reason is only written to the log.
            log.warn("Gemini request failed: {}", ex.toString());
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini did not answer. Please try again.");
        }
        return readAnswerText(responseBody);
    }

    private String sendRequest(Map<String, Object> requestBody) {
        return restClient.post()
                .uri("/v1beta/models/{model}:generateContent", getModelName())
                .header("x-goog-api-key", properties.getGemini().getApiKey().trim())
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /** The answer text is inside the response at candidates[0].content.parts[0].text. */
    private String readAnswerText(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned an empty response.");
        }

        String text;
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode firstPart = root.path("candidates").path(0).path("content").path("parts").path(0);
            text = firstPart.path("text").asText("");
        } catch (JsonProcessingException ex) {
            log.warn("Gemini sent a broken answer: {}", ex.toString());
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY, "Gemini sent an answer that we could not read. Please try again.");
        }

        if (text.isBlank()) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned no text candidate.");
        }
        return text;
    }

    private GeneratedNoteDto parseGeneratedNote(String answer, String style) {
        String json = stripCodeFences(answer);
        if (json.isEmpty()) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned an empty response.");
        }

        GeneratedNoteDto note;
        try {
            note = objectMapper.readValue(json, GeneratedNoteDto.class);
        } catch (JsonProcessingException ex) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY, "Failed to parse structured JSON from Gemini response.");
        }

        // A half note is an error, so it can never be shown or saved
        if (note == null || !note.hasRequiredCode()) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini returned a note without the brute force or optimal code. Please try again.");
        }
        return fillMissingFields(note, style);
    }

    /** Gemini can leave fields empty, so every field gets a safe value. Only the visual style keeps the diagram. */
    private GeneratedNoteDto fillMissingFields(GeneratedNoteDto note, String style) {
        String diagram = "visual".equals(style) ? textOrDefault(note.mermaidDiagram(), "") : "";
        ApproachDto betterApproach = ApproachDto.hasCode(note.betterApproach()) ? note.betterApproach() : null;

        return new GeneratedNoteDto(
                textOrDefault(note.title(), "Untitled Study Note"),
                NoteConstants.categoryOrOthers(note.category()),
                textOrDefault(note.patternOrTopic(), NoteConstants.SUBJECT),
                textOrDefault(note.problemSummary(), ""),
                textOrDefault(note.coreIntuition(), ""),
                note.bruteForce(),
                betterApproach,
                note.optimal(),
                textOrDefault(note.dryRun(), ""),
                listOrEmpty(note.edgeCasesOrTraps()),
                listOrEmpty(note.keyTakeaways()),
                diagram,
                listOrEmpty(note.tags()),
                null, null, null // the old fields are not used by new notes
        );
    }

    private String textOrDefault(String text, String defaultText) {
        return (text == null || text.isBlank()) ? defaultText : text;
    }

    private List<String> listOrEmpty(List<String> list) {
        return (list == null) ? List.of() : list;
    }

    private String parseCustomInstructions(String answer) {
        String instructions;
        try {
            JsonNode json = objectMapper.readTree(stripCodeFences(answer));
            instructions = json.path("custom_instructions").asText("").trim();
        } catch (JsonProcessingException ex) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY, "Failed to parse style clone JSON from Gemini response.");
        }

        if (instructions.isEmpty()) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned empty style instructions.");
        }
        return instructions;
    }

    private String getModelName() {
        String model = properties.getGemini().getModel();
        return (model == null || model.isBlank()) ? AppProperties.Gemini.DEFAULT_MODEL : model.trim();
    }

    private String stripCodeFences(String rawText) {
        if (rawText == null) return "";
        String trimmed = rawText.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }

    /**
     * Tells Gemini which JSON fields a note must have. Gemini writes them in this order,
     * so the optimal solution comes before the dry run and the category, which depend on it.
     */
    private Map<String, Object> buildNoteSchema() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("title", textField("Short descriptive title."));
        fields.put("pattern_or_topic", textField("e.g., Monotonic Stack / Two Pointers / Binary Search."));
        fields.put("problem_summary", textField("What is given and what to return, in simple sentences."));
        fields.put("core_intuition", textField("1-3 crisp lines tailored to the selected style."));
        fields.put("brute_force", approachField("The simplest correct solution and why it is slow.", false));
        fields.put("better_approach", approachField("A useful solution in between, or null.", true));
        fields.put("optimal", approachField("The best solution and why it works.", false));
        fields.put("dry_run", textField("Trace of the optimal code on a small example, one step per line."));
        fields.put("edge_cases_or_traps", listField("Common edge cases, pitfalls, or interview traps."));
        fields.put("key_takeaways", listField("Short points to remember."));
        fields.put("category", categoryField());
        fields.put("mermaid_diagram", textField(
                "Valid Mermaid.js flowchart string if style is \"visual\", otherwise empty string."));
        fields.put("tags", listField("Short lowercase tags for the other topics."));
        return objectSchema(fields);
    }

    /** The fields of ApproachDto. */
    private Map<String, Object> approachField(String description, boolean canBeNull) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", textField("Short name, e.g., Two nested loops."));
        fields.put("idea", textField("The idea in 1-2 simple sentences."));
        fields.put("steps", listField("The steps of the algorithm in the right order."));
        fields.put("code", textField("Complete, properly indented multi-line code (with \\n newlines)."));
        fields.put("time_complexity", textField("Only the Big-O, e.g., O(N)."));
        fields.put("space_complexity", textField("Only the Big-O, e.g., O(1)."));
        fields.put("explanation", textField("The reason for both complexities, and why it is slow or why it works."));

        Map<String, Object> schema = new LinkedHashMap<>(objectSchema(fields));
        schema.put("description", description);
        schema.put("nullable", canBeNull);
        return schema;
    }

    /** Gemini can only answer with one of our categories. */
    private Map<String, Object> categoryField() {
        return Map.of(
                "type", "STRING",
                "enum", NoteConstants.CATEGORIES,
                "description", "The main technique or data structure used in the optimal solution."
        );
    }

    private Map<String, Object> buildStyleCloneSchema() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("custom_instructions", textField(
                "2 to 4 crisp, actionable lines describing the user's formatting, tone, and structure style."));
        return objectSchema(fields);
    }

    /** Every field is required, and Gemini must write the fields in the same order as here. */
    private Map<String, Object> objectSchema(Map<String, Object> fields) {
        List<String> names = new ArrayList<>(fields.keySet());
        return Map.of("type", "OBJECT", "properties", fields, "required", names, "propertyOrdering", names);
    }

    private Map<String, Object> textField(String description) {
        return Map.of("type", "STRING", "description", description);
    }

    private Map<String, Object> listField(String description) {
        return Map.of("type", "ARRAY", "items", Map.of("type", "STRING"), "description", description);
    }

    /** A generated note and the Gemini model that wrote it. */
    public record GeneratedNoteResult(String model, GeneratedNoteDto note) {
    }

    /** The style rules found in a sample note and the Gemini model that wrote them. */
    public record StyleCloneResult(String model, String customInstructions) {
    }
}

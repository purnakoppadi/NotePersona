package com.notepersona.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.AppProperties;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.exception.ExternalServiceException;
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

@Service
public class GeminiService {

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

    public GeneratedNoteResult generateStructuredNote(
            String rawInput,
            String subject,
            String style,
            String codingLanguage,
            String customInstructions,
            byte[] imageBytes,
            String imageMimeType
    ) {
        return generateStructuredNote(
                rawInput,
                subject,
                style,
                codingLanguage,
                null,
                customInstructions,
                imageBytes,
                imageMimeType
        );
    }

    public GeneratedNoteResult generateStructuredNote(
            String rawInput,
            String subject,
            String style,
            String codingLanguage,
            String topic,
            String customInstructions,
            byte[] imageBytes,
            String imageMimeType
    ) {
        boolean hasMedia = imageBytes != null && imageBytes.length > 0;
        PromptBuilder.PromptPair prompt = promptBuilder.buildNotePrompt(
                rawInput,
                subject,
                style,
                codingLanguage,
                topic,
                customInstructions,
                hasMedia
        );

        List<Map<String, Object>> parts = new ArrayList<>();
        if (hasMedia) {
            parts.add(Map.of(
                    "inlineData",
                    Map.of(
                            "mimeType", imageMimeType,
                            "data", Base64.getEncoder().encodeToString(imageBytes)
                    )
            ));
        }
        parts.add(Map.of("text", prompt.userPrompt()));

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("systemInstruction", Map.of(
                "parts", List.of(Map.of("text", prompt.systemInstruction()))
        ));
        requestBody.put("contents", List.of(Map.of(
                "role", "user",
                "parts", parts
        )));
        requestBody.put("generationConfig", Map.of(
                "temperature", 0.3,
                "responseMimeType", "application/json",
                "responseSchema", buildNoteResponseSchema()
        ));

        String rawText = callGemini(requestBody);
        GeneratedNoteDto parsed = parseGeneratedNote(rawText, subject, style);
        return new GeneratedNoteResult(getModelName(), parsed);
    }

    public StyleCloneResult cloneStyleFromSample(String subject, String sampleNote) {
        PromptBuilder.PromptPair prompt = promptBuilder.buildStyleClonePrompt(subject, sampleNote);

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("systemInstruction", Map.of(
                "parts", List.of(Map.of("text", prompt.systemInstruction()))
        ));
        requestBody.put("contents", List.of(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", prompt.userPrompt()))
        )));
        requestBody.put("generationConfig", Map.of(
                "temperature", 0.3,
                "responseMimeType", "application/json",
                "responseSchema", buildStyleCloneSchema()
        ));

        String rawText = callGemini(requestBody);
        String cleaned = stripCodeFences(rawText);

        try {
            JsonNode node = objectMapper.readTree(cleaned);
            String instructions = node.path("custom_instructions").asText("").trim();
            if (instructions.isEmpty()) {
                throw new ExternalServiceException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini returned empty style instructions."
                );
            }
            return new StyleCloneResult(getModelName(), instructions);
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to parse style clone JSON from Gemini response."
            );
        }
    }

    public GeneratedNoteDto parseGeneratedNote(String rawText, String subject, String style) {
        String candidate = stripCodeFences(rawText);
        if (candidate.isEmpty()) {
            throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned an empty response.");
        }

        try {
            GeneratedNoteDto dto = objectMapper.readValue(candidate, GeneratedNoteDto.class);
            String title = (dto.title() == null || dto.title().isBlank()) ? "Untitled Study Note" : dto.title();
            String pattern = (dto.patternOrTopic() == null || dto.patternOrTopic().isBlank())
                    ? subject
                    : dto.patternOrTopic();
            String intuition = dto.coreIntuition() != null ? dto.coreIntuition() : "";
            String formula = dto.keyFormulaOrApproach() != null ? dto.keyFormulaOrApproach() : "";
            List<String> traps = dto.edgeCasesOrTraps() != null ? dto.edgeCasesOrTraps() : List.of();
            String complexity = (dto.timeSpaceComplexity() == null || dto.timeSpaceComplexity().isBlank())
                    ? "N/A"
                    : dto.timeSpaceComplexity();
            String code = dto.codeOrExample() != null ? dto.codeOrExample() : "";
            String mermaid = "visual".equals(style) && dto.mermaidDiagram() != null ? dto.mermaidDiagram() : "";
            List<String> tags = dto.tags() != null ? dto.tags() : List.of();

            return new GeneratedNoteDto(
                    title,
                    pattern,
                    intuition,
                    formula,
                    traps,
                    complexity,
                    code,
                    mermaid,
                    tags
            );
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to parse structured JSON from Gemini response."
            );
        }
    }

    private String callGemini(Map<String, Object> requestBody) {
        String apiKey = properties.getGemini().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "GEMINI_API_KEY is not configured on the server."
            );
        }

        String model = getModelName();
        try {
            String responseBody = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned an empty response.");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            String text = textNode.asText("");
            if (text.isBlank()) {
                throw new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Gemini returned no text candidate.");
            }
            return text;
        } catch (RestClientResponseException ex) {
            HttpStatus status = ex.getStatusCode().value() == 429
                    ? HttpStatus.TOO_MANY_REQUESTS
                    : HttpStatus.BAD_GATEWAY;
            throw new ExternalServiceException(
                    status,
                    "Gemini API request failed (" + ex.getStatusCode().value() + ")."
            );
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini API request failed: " + ex.getMessage()
            );
        }
    }

    private String getModelName() {
        String model = properties.getGemini().getModel();
        return (model == null || model.isBlank()) ? "gemini-2.5-flash" : model.trim();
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

    private Map<String, Object> buildNoteResponseSchema() {
        Map<String, Object> propertiesMap = new LinkedHashMap<>();
        propertiesMap.put("title", Map.of("type", "STRING", "description", "Short descriptive title."));
        propertiesMap.put("pattern_or_topic", Map.of("type", "STRING", "description", "e.g., Sliding Window / Permutations / Deadlocks."));
        propertiesMap.put("core_intuition", Map.of("type", "STRING", "description", "1-3 crisp lines tailored to the selected style."));
        propertiesMap.put("key_formula_or_approach", Map.of("type", "STRING", "description", "Core formula, shortcut trick, or step-by-step logic."));
        propertiesMap.put("edge_cases_or_traps", Map.of(
                "type", "ARRAY",
                "items", Map.of("type", "STRING"),
                "description", "Common edge cases, pitfalls, or exam traps."
        ));
        propertiesMap.put("time_space_complexity", Map.of("type", "STRING", "description", "e.g., O(N) time, O(1) space (or \"N/A\" for Aptitude)."));
        propertiesMap.put("code_or_example", Map.of("type", "STRING", "description", "Properly indented multi-line code snippet (with \\n newlines) OR 1 solved aptitude example."));
        propertiesMap.put("mermaid_diagram", Map.of("type", "STRING", "description", "Valid Mermaid.js flowchart string if style is \"visual\", otherwise empty string."));
        propertiesMap.put("tags", Map.of(
                "type", "ARRAY",
                "items", Map.of("type", "STRING"),
                "description", "Short lowercase topic tags."
        ));

        return Map.of(
                "type", "OBJECT",
                "properties", propertiesMap,
                "required", List.of(
                        "title",
                        "pattern_or_topic",
                        "core_intuition",
                        "key_formula_or_approach",
                        "edge_cases_or_traps",
                        "time_space_complexity",
                        "code_or_example",
                        "mermaid_diagram",
                        "tags"
                )
        );
    }

    private Map<String, Object> buildStyleCloneSchema() {
        return Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "custom_instructions", Map.of(
                                "type", "STRING",
                                "description", "2 to 4 crisp, actionable lines describing the user's formatting, tone, and structure style."
                        )
                ),
                "required", List.of("custom_instructions")
        );
    }

    public record GeneratedNoteResult(String model, GeneratedNoteDto note) {
    }

    public record StyleCloneResult(String model, String customInstructions) {
    }
}

package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.config.AppProperties;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.service.GeminiService;
import com.notepersona.service.PromptBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiServiceTest {

    private AppProperties properties;
    private ObjectMapper objectMapper;
    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer mockServer;
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        properties = new AppProperties();
        properties.getGemini().setApiKey("test-api-key");
        properties.getGemini().setModel("gemini-2.5-flash");
        properties.getGemini().setBaseUrl("https://generativelanguage.googleapis.com");

        objectMapper = new ObjectMapper();
        restClientBuilder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        geminiService = new GeminiService(restClientBuilder, properties, new PromptBuilder(), objectMapper);
    }

    @Test
    void generateStructuredNoteSendsSchemaAndParsesNineFields() throws Exception {
        String innerJson = """
                ```json
                {
                  "title": "Binary Search on Answer",
                  "pattern_or_topic": "Binary Search",
                  "core_intuition": "Monotonic predicate lets us halve the search space.",
                  "key_formula_or_approach": "mid = left + (right - left) / 2",
                  "edge_cases_or_traps": ["Integer overflow on mid", "Off-by-one bounds"],
                  "time_space_complexity": "O(N log M) time, O(1) space",
                  "code_or_example": "int solve(int[] a) {\\n  return 0;\\n}",
                  "mermaid_diagram": "flowchart TD\\n  A[Start] --> B[Check mid]",
                  "tags": ["binary-search", "dsa"]
                }
                ```
                """;

        String apiResponse = objectMapper.writeValueAsString(Map.of(
                "candidates", new Object[]{
                        Map.of("content", Map.of(
                                "parts", new Object[]{Map.of("text", innerJson)}
                        ))
                }
        ));

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-api-key"))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andExpect(jsonPath("$.generationConfig.responseSchema.required.length()").value(9))
                .andExpect(jsonPath("$.systemInstruction.parts[0].text", containsString("Preferred Coding Language: Java.")))
                .andRespond(withSuccess(apiResponse, MediaType.APPLICATION_JSON));

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                "Allocate minimum pages",
                "DSA",
                "visual",
                "Java",
                "Keep concise",
                null,
                null
        );

        mockServer.verify();
        GeneratedNoteDto note = result.note();
        assertThat(result.model()).isEqualTo("gemini-2.5-flash");
        assertThat(note.title()).isEqualTo("Binary Search on Answer");
        assertThat(note.patternOrTopic()).isEqualTo("Binary Search");
        assertThat(note.edgeCasesOrTraps()).containsExactly("Integer overflow on mid", "Off-by-one bounds");
        assertThat(note.codeOrExample()).contains("\n");
        assertThat(note.mermaidDiagram()).startsWith("flowchart TD");
        assertThat(note.tags()).containsExactly("binary-search", "dsa");
    }

    @Test
    void generateStructuredNoteClearsMermaidForNonVisualStyleAndSupportsInlineImage() throws Exception {
        String innerJson = """
                {
                  "title": "Locks",
                  "pattern_or_topic": "Concurrency",
                  "core_intuition": "Mutex ensures mutual exclusion.",
                  "key_formula_or_approach": "Acquire before critical section.",
                  "edge_cases_or_traps": ["Deadlock"],
                  "time_space_complexity": "N/A",
                  "code_or_example": "lock();",
                  "mermaid_diagram": "flowchart TD\\n  A --> B",
                  "tags": ["os"]
                }
                """;

        String apiResponse = objectMapper.writeValueAsString(Map.of(
                "candidates", new Object[]{
                        Map.of("content", Map.of(
                                "parts", new Object[]{Map.of("text", innerJson)}
                        ))
                }
        ));

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.contents[0].parts[0].inlineData.mimeType").value("image/png"))
                .andExpect(jsonPath("$.contents[0].parts[0].inlineData.data", containsString("aGVsbG8=")))
                .andRespond(withSuccess(apiResponse, MediaType.APPLICATION_JSON));

        GeminiService.GeneratedNoteResult result = geminiService.generateStructuredNote(
                "Explain mutex",
                "Core CS",
                "cheat_sheet",
                "Java",
                "",
                "hello".getBytes(StandardCharsets.UTF_8),
                "image/png"
        );

        mockServer.verify();
        assertThat(result.note().mermaidDiagram()).isEmpty();
    }

    @Test
    void cloneStyleParsesCustomInstructionsAndHandlesMissingApiKeyOrRateLimit() throws Exception {
        String cloneResponse = objectMapper.writeValueAsString(Map.of(
                "candidates", new Object[]{
                        Map.of("content", Map.of(
                                "parts", new Object[]{
                                        Map.of("text", "{\"custom_instructions\":\"Use bullets.\\nHighlight traps.\"}")
                                }
                        ))
                }
        ));

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andRespond(withSuccess(cloneResponse, MediaType.APPLICATION_JSON));

        GeminiService.StyleCloneResult cloneResult = geminiService.cloneStyleFromSample("DSA", "- Use bullets");
        assertThat(cloneResult.customInstructions()).isEqualTo("Use bullets.\nHighlight traps.");

        mockServer.reset();
        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> geminiService.cloneStyleFromSample("DSA", "- Use bullets"))
                .isInstanceOf(ExternalServiceException.class)
                .satisfies(ex -> assertThat(((ExternalServiceException) ex).getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS));

        properties.getGemini().setApiKey("");
        assertThatThrownBy(() -> geminiService.cloneStyleFromSample("DSA", "- Use bullets"))
                .isInstanceOf(ExternalServiceException.class)
                .satisfies(ex -> assertThat(((ExternalServiceException) ex).getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }

    @Test
    void promptBuilderIsolatesAptitudeAndCoreCsFromCodingLanguage() {
        PromptBuilder builder = new PromptBuilder();

        PromptBuilder.PromptPair aptPrompt = builder.buildNotePrompt(
                "Two trains problem",
                "Aptitude",
                "cheat_sheet",
                "Java",
                "Time, Speed & Distance",
                "",
                false
        );
        assertThat(aptPrompt.systemInstruction())
                .contains("NEVER write Java, Python, C++, or any programming code")
                .contains("Aptitude Topic / Category: Time, Speed & Distance.")
                .doesNotContain("Preferred Coding Language");
        assertThat(aptPrompt.userPrompt())
                .doesNotContain("coding_language");

        PromptBuilder.PromptPair corePrompt = builder.buildNotePrompt(
                "Explain ACID properties",
                "Core CS",
                "cheat_sheet",
                "Python",
                "DBMS & SQL",
                "",
                false
        );
        assertThat(corePrompt.systemInstruction())
                .contains("Do NOT write unnecessary Java/Python/C++ boilerplate code")
                .contains("Core Subject Area: DBMS & SQL.")
                .doesNotContain("Preferred Coding Language");
        assertThat(corePrompt.userPrompt())
                .doesNotContain("coding_language");

        PromptBuilder.PromptPair dsaPrompt = builder.buildNotePrompt(
                "Two sum",
                "DSA",
                "cheat_sheet",
                "Python",
                null,
                "",
                false
        );
        assertThat(dsaPrompt.systemInstruction())
                .contains("Preferred Coding Language: Python.");
        assertThat(dsaPrompt.userPrompt())
                .contains("coding_language: Python");
    }
}

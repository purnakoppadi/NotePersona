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
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests GeminiService and PromptBuilder with a fake Gemini server, so no real API calls are made. */
class GeminiServiceTest {

    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";

    private static final String FULL_NOTE = """
            ```json
            {
              "title": "Next Greater Element",
              "category": "Stack",
              "pattern_or_topic": "Monotonic Stack",
              "problem_summary": "Find the next greater element for every element.",
              "core_intuition": "Smaller elements wait on the stack.",
              "brute_force": {
                "name": "Two nested loops",
                "idea": "Look to the right of every element.",
                "steps": ["Take an element", "Search to the right"],
                "code": "int[] slow(int[] a) {\\n    return a;\\n}",
                "time_complexity": "O(N^2)",
                "space_complexity": "O(1)",
                "explanation": "Slow, because every pair is checked."
              },
              "better_approach": null,
              "optimal": {
                "name": "Monotonic stack",
                "idea": "Keep a decreasing stack.",
                "steps": ["Pop smaller elements", "Push the element"],
                "code": "int[] fast(int[] a) {\\n    return a;\\n}",
                "time_complexity": "O(N)",
                "space_complexity": "O(N)",
                "explanation": "Works, because every element is pushed once."
              },
              "dry_run": "i=0: stack=[2]\\ni=1: stack=[5]",
              "edge_cases_or_traps": ["Decreasing array", "Equal elements"],
              "key_takeaways": ["Store indexes, not values"],
              "mermaid_diagram": "flowchart TD\\n  A[Start] --> B[Push]",
              "tags": ["arrays", "monotonic-stack"]
            }
            ```
            """;

    private static final String NOTE_WITH_EMPTY_FIELDS = """
            {
              "title": "",
              "category": "Magic",
              "pattern_or_topic": "",
              "brute_force": {"code": "slow();"},
              "better_approach": {"name": "None", "code": ""},
              "optimal": {"code": "fast();"},
              "mermaid_diagram": "flowchart TD\\n  A --> B"
            }
            """;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private AppProperties properties;
    private MockRestServiceServer mockServer;
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        properties = new AppProperties();
        properties.getGemini().setApiKey("test-api-key");
        properties.getGemini().setModel(MODEL);
        properties.getGemini().setBaseUrl("https://generativelanguage.googleapis.com");

        RestClient.Builder restClientBuilder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        geminiService = new GeminiService(restClientBuilder, properties, new PromptBuilder(), objectMapper);
    }

    @Test
    void sendsApiKeyPromptAndSchema() throws Exception {
        mockServer.expect(requestTo(GEMINI_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-api-key"))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andExpect(jsonPath("$.systemInstruction.parts[0].text",
                        containsString("Preferred Coding Language: Java.")))
                .andRespond(withSuccess(geminiResponse(FULL_NOTE), MediaType.APPLICATION_JSON));

        generateNote("visual");

        mockServer.verify();
    }

    @Test
    void schemaHasTheNewFieldsAndTheCategoryList() throws Exception {
        String schema = "$.generationConfig.responseSchema";
        mockServer.expect(requestTo(GEMINI_URL))
                .andExpect(jsonPath(schema + ".required.length()").value(13))
                .andExpect(jsonPath(schema + ".properties.category.enum.length()").value(20))
                .andExpect(jsonPath(schema + ".properties.optimal.required.length()").value(7))
                .andExpect(jsonPath(schema + ".properties.optimal.nullable").value(false))
                .andExpect(jsonPath(schema + ".properties.better_approach.nullable").value(true))
                .andExpect(jsonPath(schema + ".propertyOrdering[6]").value("optimal"))
                .andExpect(jsonPath(schema + ".propertyOrdering[7]").value("dry_run"))
                .andRespond(withSuccess(geminiResponse(FULL_NOTE), MediaType.APPLICATION_JSON));

        generateNote("visual");

        mockServer.verify();
    }

    @Test
    void readsTheTextFieldsFromTheAnswer() throws Exception {
        GeminiService.GeneratedNoteResult result = generateNoteFrom(FULL_NOTE, "visual");
        GeneratedNoteDto note = result.note();

        assertThat(result.model()).isEqualTo(MODEL);
        assertThat(note.title()).isEqualTo("Next Greater Element");
        assertThat(note.category()).isEqualTo("Stack");
        assertThat(note.patternOrTopic()).isEqualTo("Monotonic Stack");
        assertThat(note.problemSummary()).startsWith("Find the next greater");
        assertThat(note.coreIntuition()).startsWith("Smaller elements");
        assertThat(note.dryRun()).contains("\n");
        assertThat(note.edgeCasesOrTraps()).containsExactly("Decreasing array", "Equal elements");
        assertThat(note.keyTakeaways()).containsExactly("Store indexes, not values");
        assertThat(note.mermaidDiagram()).startsWith("flowchart TD");
        assertThat(note.tags()).containsExactly("arrays", "monotonic-stack");
    }

    @Test
    void readsTheApproachesFromTheAnswer() throws Exception {
        GeneratedNoteDto note = generateNoteFrom(FULL_NOTE, "visual").note();

        assertThat(note.bruteForce().timeComplexity()).isEqualTo("O(N^2)");
        assertThat(note.bruteForce().explanation()).startsWith("Slow, because");
        assertThat(note.betterApproach()).isNull();
        assertThat(note.optimal().name()).isEqualTo("Monotonic stack");
        assertThat(note.optimal().idea()).isEqualTo("Keep a decreasing stack.");
        assertThat(note.optimal().steps()).containsExactly("Pop smaller elements", "Push the element");
        assertThat(note.optimal().code()).contains("\n    return a;");
        assertThat(note.optimal().spaceComplexity()).isEqualTo("O(N)");
    }

    @Test
    void fillsEmptyFieldsAndRemovesDiagramIfStyleIsNotVisual() throws Exception {
        GeneratedNoteDto note = generateNoteFrom(NOTE_WITH_EMPTY_FIELDS, "cheat_sheet").note();

        assertThat(note.title()).isEqualTo("Untitled Study Note");
        assertThat(note.patternOrTopic()).isEqualTo("DSA");
        assertThat(note.coreIntuition()).isEmpty();
        assertThat(note.keyTakeaways()).isEmpty();
        assertThat(note.tags()).isEmpty();
        assertThat(note.mermaidDiagram()).isEmpty();
        assertThat(note.betterApproach()).isNull(); // it had no code
    }

    @Test
    void unknownCategoryBecomesOthers() throws Exception {
        GeneratedNoteDto note = generateNoteFrom(NOTE_WITH_EMPTY_FIELDS, "cheat_sheet").note();

        assertThat(note.category()).isEqualTo("Others");
    }

    @Test
    void noteWithoutBruteForceOrOptimalCodeReturns502() {
        List<String> halfNotes = List.of(
                "{\"title\": \"No approaches\"}",
                "{\"brute_force\": {\"code\": \"slow();\"}}",
                "{\"brute_force\": {\"code\": \"slow();\"}, \"optimal\": {\"name\": \"No code\"}}",
                "{\"brute_force\": {\"code\": \"slow();\"}, \"optimal\": {\"code\": \"  \"}}",
                "{\"brute_force\": null, \"optimal\": {\"code\": \"fast();\"}}"
        );

        for (String halfNote : halfNotes) {
            ExternalServiceException error = assertThrows(
                    ExternalServiceException.class, () -> generateNoteFrom(halfNote, "cheat_sheet"));
            assertThat(error.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY);
        }
    }

    @Test
    void sendsImageAsBase64() throws Exception {
        mockServer.expect(requestTo(GEMINI_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.contents[0].parts[0].inlineData.mimeType").value("image/png"))
                .andExpect(jsonPath("$.contents[0].parts[0].inlineData.data").value("aGVsbG8="))
                .andRespond(withSuccess(geminiResponse(FULL_NOTE), MediaType.APPLICATION_JSON));

        byte[] imageBytes = "hello".getBytes(StandardCharsets.UTF_8);
        geminiService.generateStructuredNote("Two sum", "cheat_sheet", "Java", "", imageBytes, "image/png");

        mockServer.verify();
    }

    @Test
    void cloneStyleReturnsCustomInstructions() throws Exception {
        String answer = "{\"custom_instructions\":\"Use bullets.\\nHighlight traps.\"}";
        mockServer.expect(requestTo(GEMINI_URL))
                .andRespond(withSuccess(geminiResponse(answer), MediaType.APPLICATION_JSON));

        GeminiService.StyleCloneResult result = geminiService.cloneStyleFromSample("- Use bullets");

        assertThat(result.customInstructions()).isEqualTo("Use bullets.\nHighlight traps.");
    }

    @Test
    void tooManyRequestsReturns429() {
        mockServer.expect(requestTo(GEMINI_URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> geminiService.cloneStyleFromSample("- Use bullets"));

        assertThat(error.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void busyGeminiReturns503AndOtherErrorsReturn502() {
        for (HttpStatus fromGemini : List.of(HttpStatus.SERVICE_UNAVAILABLE, HttpStatus.INTERNAL_SERVER_ERROR)) {
            mockServer.reset();
            mockServer.expect(requestTo(GEMINI_URL)).andRespond(withStatus(fromGemini));

            ExternalServiceException error = assertThrows(
                    ExternalServiceException.class, () -> geminiService.cloneStyleFromSample("- Use bullets"));

            boolean isBusy = fromGemini == HttpStatus.SERVICE_UNAVAILABLE;
            assertThat(error.getStatus()).isEqualTo(isBusy ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY);
        }
    }

    @Test
    void answerThatIsNotJsonReturns502() {
        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> generateNoteFrom("Sorry, I cannot help.", "cheat_sheet"));

        assertThat(error.getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY);
    }

    @Test
    void missingApiKeyReturns503() {
        properties.getGemini().setApiKey("");

        ExternalServiceException error = assertThrows(
                ExternalServiceException.class, () -> geminiService.cloneStyleFromSample("- Use bullets"));

        assertThat(error.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void defaultModelIsUsedWhenModelIsBlank() {
        assertThat(new AppProperties().getGemini().getModel()).isEqualTo(MODEL);

        properties.getGemini().setModel(" ");
        mockServer.expect(requestTo(GEMINI_URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThrows(ExternalServiceException.class, () -> geminiService.cloneStyleFromSample("- Use bullets"));
        mockServer.verify();
    }

    @Test
    void promptContainsLanguageCategoriesAndCustomInstructions() {
        PromptBuilder.PromptPair prompt = new PromptBuilder()
                .buildNotePrompt("Two sum", "cheat_sheet", "Python", "Keep it short", false);

        assertThat(prompt.systemInstruction())
                .contains("Preferred Coding Language: Python.")
                .contains("complete working Python solution")
                .contains("one from this list: Array, String, Hashing")
                .contains("Next Greater Element -> Stack")
                .contains("Custom User Instructions (follow closely): Keep it short");
        assertThat(prompt.userPrompt())
                .contains("DSA study note (coding_language: Python)")
                .contains("Two sum");
    }

    private GeminiService.GeneratedNoteResult generateNote(String style) {
        return geminiService.generateStructuredNote(
                "Allocate minimum pages", style, "Java", "Keep concise", null, null);
    }

    /** The fake Gemini server answers with this text. */
    private GeminiService.GeneratedNoteResult generateNoteFrom(String answer, String style) throws Exception {
        mockServer.reset();
        mockServer.expect(requestTo(GEMINI_URL))
                .andRespond(withSuccess(geminiResponse(answer), MediaType.APPLICATION_JSON));
        return generateNote(style);
    }

    /** Puts the text into the same JSON structure that the real Gemini API uses. */
    private String geminiResponse(String text) throws Exception {
        Map<String, Object> content = Map.of("parts", List.of(Map.of("text", text)));
        return objectMapper.writeValueAsString(Map.of("candidates", List.of(Map.of("content", content))));
    }
}

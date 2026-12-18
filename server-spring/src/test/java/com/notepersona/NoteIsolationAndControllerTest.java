package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.entity.Note;
import com.notepersona.entity.User;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.service.GeminiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NoteIsolationAndControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private StyleProfileRepository styleProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private GeminiService geminiService;

    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        noteRepository.deleteAll();
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();

        tokenA = registerAndGetToken("User A", "usera@example.com");
        tokenB = registerAndGetToken("User B", "userb@example.com");
    }

    @Test
    void notesAndProfileAreStrictlyIsolatedPerAuthenticatedUser() throws Exception {
        String noteIdA1 = saveSampleNote(tokenA, "DSA", "Sliding Window Max", "Find max in window", List.of("arrays", "window"));
        String noteIdA2 = saveSampleNote(tokenA, "Core CS", "Deadlock Conditions", "Coffman conditions", List.of("os"));

        // User A sees both notes and tags
        mockMvc.perform(get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(2))
                .andExpect(jsonPath("$.available_tags.length()").value(3));

        // User A filters by subject and search
        mockMvc.perform(get("/api/notes")
                        .param("subject", "DSA")
                        .param("search", "Sliding")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(1))
                .andExpect(jsonPath("$.notes[0].id").value(noteIdA1));

        // User B cannot see, delete, revise, or regenerate User A's notes
        mockMvc.perform(get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(0));

        mockMvc.perform(delete("/api/notes/{id}", noteIdA1)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(patch("/api/notes/{id}/revise", noteIdA1)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(post("/api/notes/{id}/regenerate", noteIdA1)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"style\":\"visual\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // User A marks noteA1 revised; noteA2 (unrevised) should come first in revision deck
        mockMvc.perform(patch("/api/notes/{id}/revise", noteIdA1)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.note.last_revised_at").isNotEmpty());

        mockMvc.perform(get("/api/notes/revision-deck")
                        .param("limit", "5")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(2))
                .andExpect(jsonPath("$.notes[0].id").value(noteIdA2))
                .andExpect(jsonPath("$.notes[1].id").value(noteIdA1));

        // User A can delete their own note
        mockMvc.perform(delete("/api/notes/{id}", noteIdA2)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.deleted_id").value(noteIdA2));
    }

    @Test
    void generateRegenerateMediaAndProfileCloneWorkWithMockedGemini() throws Exception {
        GeneratedNoteDto sampleGenerated = new GeneratedNoteDto(
                "Two Sum HashMap",
                "Hashing",
                "Store complement while scanning once.",
                "if (map.containsKey(target - nums[i])) return pair",
                List.of("Do not reuse same index twice"),
                "O(N) time, O(N) space",
                "int[] twoSum(int[] nums, int target) {\n    return new int[]{};\n}",
                "flowchart TD\n  A[Start] --> B[Lookup]",
                List.of("arrays", "hashing")
        );

        when(geminiService.generateStructuredNote(
                any(), eq("DSA"), any(), any(), any(), any(), isNull(), isNull()
        )).thenReturn(new GeminiService.GeneratedNoteResult("gemini-2.5-flash", sampleGenerated));

        when(geminiService.generateStructuredNote(
                any(), eq("DSA"), any(), any(), any(), any(), any(byte[].class), eq("image/png")
        )).thenReturn(new GeminiService.GeneratedNoteResult("gemini-2.5-flash", sampleGenerated));

        when(geminiService.generateStructuredNote(
                any(), eq("Aptitude"), any(), isNull(), any(), any(), isNull(), isNull()
        )).thenReturn(new GeminiService.GeneratedNoteResult("gemini-2.5-flash", sampleGenerated));

        when(geminiService.generateStructuredNote(
                any(), eq("Core CS"), any(), isNull(), any(), any(), isNull(), isNull()
        )).thenReturn(new GeminiService.GeneratedNoteResult("gemini-2.5-flash", sampleGenerated));

        when(geminiService.cloneStyleFromSample(eq("DSA"), any()))
                .thenReturn(new GeminiService.StyleCloneResult("gemini-2.5-flash", "Use crisp bullets.\nAlways show edge cases."));

        // Update User A profile
        String profileUpdate = objectMapper.writeValueAsString(Map.of(
                "coding_language", "Python",
                "default_style", "visual",
                "style_profiles", Map.of("DSA", "Keep formulas first")
        ));

        mockMvc.perform(put("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.coding_language").value("Python"))
                .andExpect(jsonPath("$.user.default_style").value("visual"))
                .andExpect(jsonPath("$.style_profiles.DSA").value("Keep formulas first"));

        // Clone style
        mockMvc.perform(post("/api/profile/clone-style")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subject", "DSA",
                                "sample_note", "- Pattern: Two Pointers\n- Edge case: empty array"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.custom_instructions").value("Use crisp bullets.\nAlways show edge cases."));

        // Generate note (uses User A's profile defaults when style/coding_language omitted)
        mockMvc.perform(post("/api/notes/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subject", "DSA",
                                "raw_input", "Two sum problem"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.meta.style").value("visual"))
                .andExpect(jsonPath("$.meta.coding_language").value("Python"))
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"));

        // Generate from media (PNG)
        MockMultipartFile pngFile = new MockMultipartFile(
                "image",
                "problem.png",
                "image/png",
                new byte[]{1, 2, 3, 4}
        );

        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .file(pngFile)
                        .param("subject", "DSA")
                        .param("raw_input", "Solve this")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.meta.media_attached").value(true))
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"));

        // Unsupported media MIME type returns 400
        MockMultipartFile gifFile = new MockMultipartFile(
                "image",
                "bad.gif",
                "image/gif",
                new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .file(gifFile)
                        .param("subject", "DSA")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Save and regenerate
        String savedId = saveSampleNote(tokenA, "DSA", "Old Title", "Two sum raw", List.of("arrays"));
        mockMvc.perform(post("/api/notes/{id}/regenerate", savedId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"style\":\"visual\",\"coding_language\":\"Java\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.model").value("gemini-2.5-flash"))
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"))
                .andExpect(jsonPath("$.note.style").value("visual"));

        // Non-DSA subjects (Aptitude and Core CS) clear coding_language even if supplied
        mockMvc.perform(post("/api/notes/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subject", "Aptitude",
                                "raw_input", "Speed distance problem",
                                "coding_language", "Java",
                                "topic", "Time, Speed & Distance"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.subject").value("Aptitude"))
                .andExpect(jsonPath("$.meta.coding_language").value(nullValue()));

        mockMvc.perform(post("/api/notes/generate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subject", "Core CS",
                                "raw_input", "Explain Deadlocks",
                                "coding_language", "Python",
                                "topic", "Operating Systems (OS)"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.subject").value("Core CS"))
                .andExpect(jsonPath("$.meta.coding_language").value(nullValue()));

        // Saving an Aptitude note forces coding_language to null
        mockMvc.perform(post("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subject", "Aptitude",
                                "style", "cheat_sheet",
                                "coding_language", "Java",
                                "title", "Train Speed",
                                "raw_input", "Two trains...",
                                "generated_json", sampleGenerated,
                                "tags", List.of("trains")
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note.coding_language").value(nullValue()));
    }

    @Test
    void timeWindowFilteringWorksForNotesAndRevisionDeckAndRespectsUserIsolation() throws Exception {
        User userA = userRepository.findByEmailIgnoreCase("usera@example.com").orElseThrow();
        User userB = userRepository.findByEmailIgnoreCase("userb@example.com").orElseThrow();

        Instant now = Instant.now();
        saveNoteWithTimestamp(userA, "DSA", "3 Days Old", now.minus(3, ChronoUnit.DAYS), null);
        saveNoteWithTimestamp(userA, "DSA", "15 Days Old", now.minus(15, ChronoUnit.DAYS), null);
        saveNoteWithTimestamp(userA, "Aptitude", "45 Days Old", now.minus(45, ChronoUnit.DAYS), null);
        saveNoteWithTimestamp(userA, "DSA", "90 Days Old", now.minus(90, ChronoUnit.DAYS), null);

        // User B has a recent note that must never leak into User A's results
        saveNoteWithTimestamp(userB, "DSA", "User B Recent", now.minus(1, ChronoUnit.DAYS), null);

        // All time for User A: 4 notes
        mockMvc.perform(get("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(4));

        // Last 7 days: only "3 Days Old"
        mockMvc.perform(get("/api/notes")
                        .param("days", "7")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(1))
                .andExpect(jsonPath("$.notes[0].title").value("3 Days Old"));

        // Last 30 days: "3 Days Old" and "15 Days Old"
        mockMvc.perform(get("/api/notes")
                        .param("days", "30")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(2));

        // Last 60 days filtered by DSA: "3 Days Old" and "15 Days Old" (excludes 45-day Aptitude & 90-day DSA)
        mockMvc.perform(get("/api/notes")
                        .param("days", "60")
                        .param("subject", "DSA")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(2));

        // Last 60 days across all subjects: 3 notes
        mockMvc.perform(get("/api/notes")
                        .param("days", "60")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(3));

        // Revision deck with days=30 & limit=50 returns 2 notes sorted oldest createdAt first
        mockMvc.perform(get("/api/notes/revision-deck")
                        .param("days", "30")
                        .param("limit", "50")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(2))
                .andExpect(jsonPath("$.notes[0].title").value("15 Days Old"))
                .andExpect(jsonPath("$.notes[1].title").value("3 Days Old"));

        // User B only sees their own 1 note for days=7
        mockMvc.perform(get("/api/notes/revision-deck")
                        .param("days", "7")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(1))
                .andExpect(jsonPath("$.notes[0].title").value("User B Recent"));

        // Invalid days values return 400
        mockMvc.perform(get("/api/notes")
                        .param("days", "0")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/notes/revision-deck")
                        .param("days", "-7")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private void saveNoteWithTimestamp(
            User owner,
            String subject,
            String title,
            Instant createdAt,
            Instant lastRevisedAt
    ) throws Exception {
        GeneratedNoteDto noteDto = new GeneratedNoteDto(
                title,
                subject + " Pattern",
                "Core intuition",
                "Approach",
                List.of("Trap"),
                "O(N)",
                "code()",
                "",
                List.of("tag1")
        );
        Note note = new Note();
        note.setUser(owner);
        note.setSubject(subject);
        note.setStyle("cheat_sheet");
        note.setCodingLanguage("Java");
        note.setTitle(title);
        note.setRawInput("raw " + title);
        note.setGeneratedJson(objectMapper.writeValueAsString(noteDto));
        note.setTags(objectMapper.writeValueAsString(List.of("tag1")));
        note.setCreatedAt(createdAt);
        note.setLastRevisedAt(lastRevisedAt);
        noteRepository.save(note);
    }

    private String registerAndGetToken(String name, String email) throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name", name,
                "email", email,
                "password", "password123"
        ));
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    private String saveSampleNote(
            String token,
            String subject,
            String title,
            String rawInput,
            List<String> tags
    ) throws Exception {
        GeneratedNoteDto noteDto = new GeneratedNoteDto(
                title,
                subject + " Pattern",
                "Core intuition line",
                "Formula line",
                List.of("Edge case 1"),
                "O(N)",
                "code()",
                "",
                tags
        );
        String payload = objectMapper.writeValueAsString(Map.of(
                "subject", subject,
                "style", "cheat_sheet",
                "coding_language", "Java",
                "title", title,
                "raw_input", rawInput,
                "generated_json", noteDto,
                "tags", tags
        ));

        MvcResult result = mockMvc.perform(post("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("note").get("id").asText();
    }
}

package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.entity.Note;
import com.notepersona.entity.StyleProfile;
import com.notepersona.entity.User;
import com.notepersona.exception.ExternalServiceException;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests notes and profile with two users, an in-memory database and a fake GeminiService. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NoteIsolationAndControllerTest {

    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String EMAIL_A = "usera@example.com";
    private static final String EMAIL_B = "userb@example.com";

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

    // Values for the Authorization header, for example "Bearer abc123"
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        noteRepository.deleteAll();
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();
        tokenA = registerAndGetToken("User A", EMAIL_A);
        tokenB = registerAndGetToken("User B", EMAIL_B);

        GeneratedNoteDto geminiNote = TestNotes.fullNote("Two Sum HashMap", "Hashing", List.of("arrays", "hashing"));
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenReturn(new GeminiService.GeneratedNoteResult(MODEL, geminiNote));
        when(geminiService.cloneStyleFromSample(any()))
                .thenReturn(new GeminiService.StyleCloneResult(MODEL, "Use crisp bullets.\nAlways show edge cases."));
    }

    // ----- List, search and tags -----

    @Test
    void userSeesOwnNotesAndTags() throws Exception {
        saveNote(tokenA, "Sliding Window Max", List.of("arrays", "window"));
        saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(get("/api/notes").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(2))
                .andExpect(jsonPath("$.available_tags.length()").value(3));
    }

    @Test
    void searchLooksAtTitleAndPattern() throws Exception {
        String slidingWindowId = saveNote(tokenA, "Sliding Window Max", List.of("window"));
        saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(get("/api/notes?search=sliding").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(1))
                .andExpect(jsonPath("$.notes[0].id").value(slidingWindowId));

        // Every sample note has the pattern "Sample Pattern"
        mockMvc.perform(get("/api/notes?search=sample").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(2));
    }

    @Test
    void tagFilterKeepsAllTagsAvailable() throws Exception {
        saveNote(tokenA, "Sliding Window Max", List.of("arrays", "window"));
        String twoSumId = saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(get("/api/notes?tag=Hashing").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(1))
                .andExpect(jsonPath("$.notes[0].id").value(twoSumId))
                .andExpect(jsonPath("$.available_tags.length()").value(3));
    }

    @Test
    void tagsAreCleanedWhenNoteIsSaved() throws Exception {
        saveNote(tokenA, "Two Sum", List.of(" Arrays ", "arrays", " ", "DP"));

        mockMvc.perform(get("/api/notes").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes[0].tags.length()").value(2))
                .andExpect(jsonPath("$.notes[0].tags[0]").value("arrays"))
                .andExpect(jsonPath("$.notes[0].tags[1]").value("dp"));
    }

    @Test
    void metaListsStylesAndLanguagesWithoutSubjects() throws Exception {
        mockMvc.perform(get("/api/notes/meta").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.styles.length()").value(4))
                .andExpect(jsonPath("$.styles[0].id").value("cheat_sheet"))
                .andExpect(jsonPath("$.styles[0].description").isNotEmpty())
                .andExpect(jsonPath("$.coding_languages.length()").value(3))
                .andExpect(jsonPath("$.subjects").doesNotExist());
    }

    // ----- Delete and revise -----

    @Test
    void otherUserCannotSeeOrChangeNotes() throws Exception {
        String noteId = saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(get("/api/notes").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(0));
        expectNoteIsNotFound(noteId, tokenB);
    }

    @Test
    void userCanDeleteOwnNote() throws Exception {
        String noteId = saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(delete("/api/notes/" + noteId).header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.deleted_id").value(noteId));

        assertThat(noteRepository.count()).isEqualTo(0);
    }

    @Test
    void revisedNoteMovesToTheEndOfTheDeck() throws Exception {
        String firstId = saveNote(tokenA, "Sliding Window Max", List.of("window"));
        String secondId = saveNote(tokenA, "Two Sum", List.of("hashing"));

        mockMvc.perform(patch("/api/notes/" + firstId + "/revise").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.note.last_revised_at").isNotEmpty());

        mockMvc.perform(get("/api/notes/revision-deck?limit=5").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(2))
                .andExpect(jsonPath("$.notes[0].id").value(secondId))
                .andExpect(jsonPath("$.notes[1].id").value(firstId));
    }

    // ----- Days filter -----

    @Test
    void notesCanBeFilteredByDays() throws Exception {
        saveNotesOfDifferentAges();

        expectNoteCount("/api/notes", 4);
        expectNoteCount("/api/notes?days=30", 2);
        expectNoteCount("/api/notes?days=60", 3);
        expectNoteCount("/api/notes?days=7", 1)
                .andExpect(jsonPath("$.notes[0].title").value("3 Days Old"));
    }

    @Test
    void deckCanBeFilteredByDays() throws Exception {
        saveNotesOfDifferentAges();

        // The oldest note comes first
        mockMvc.perform(get("/api/notes/revision-deck?days=30&limit=50").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(2))
                .andExpect(jsonPath("$.notes[0].title").value("15 Days Old"))
                .andExpect(jsonPath("$.notes[1].title").value("3 Days Old"));

        mockMvc.perform(get("/api/notes/revision-deck?days=7").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_in_deck").value(1))
                .andExpect(jsonPath("$.notes[0].title").value("User B Recent"));
    }

    @Test
    void daysMustBeBetweenOneDayAndTenYears() throws Exception {
        for (String url : List.of("/api/notes?days=0", "/api/notes/revision-deck?days=-7", "/api/notes?days=99999999")) {
            mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, tokenA))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
    }

    // ----- Old notes that are not DSA -----

    @Test
    void oldNotesAreHiddenButNotDeleted() throws Exception {
        String dsaId = saveNote(tokenA, "Two Sum", List.of("hashing"));
        Note oldNote = saveNoteInDatabase(EMAIL_A, "Old Subject", "Old Note", 1);

        // Only the DSA note and its tag are visible, with and without the days filter
        for (String filter : List.of("", "?days=7")) {
            mockMvc.perform(get("/api/notes" + filter).header(HttpHeaders.AUTHORIZATION, tokenA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.notes.length()").value(1))
                    .andExpect(jsonPath("$.notes[0].id").value(dsaId))
                    .andExpect(jsonPath("$.available_tags.length()").value(1));
            mockMvc.perform(get("/api/notes/revision-deck" + filter).header(HttpHeaders.AUTHORIZATION, tokenA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total_in_deck").value(1))
                    .andExpect(jsonPath("$.notes[0].id").value(dsaId));
        }

        // Even the owner cannot change the old note, but it is still in the database
        expectNoteIsNotFound(oldNote.getId().toString(), tokenA);
        assertThat(noteRepository.existsById(oldNote.getId())).isTrue();
    }

    @Test
    void oldStyleProfileIsNotShown() throws Exception {
        StyleProfile oldProfile = new StyleProfile();
        oldProfile.setUser(findUser(EMAIL_A));
        oldProfile.setSubject("Old Subject");
        oldProfile.setCustomInstructions("Old rules");
        styleProfileRepository.save(oldProfile);

        mockMvc.perform(get("/api/profile").header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.custom_instructions").value(""));
    }

    @Test
    void savedNoteAlwaysHasSubjectDsa() throws Exception {
        String body = toJson(Map.of(
                "subject", "Old Subject",
                "title", "Two Sum",
                "raw_input", "Find a pair",
                "generated_json", TestNotes.fullNote("Two Sum", "Hashing", List.of())
        ));

        mockMvc.perform(postJson("/api/notes", tokenA, body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note.subject").doesNotExist())
                .andExpect(jsonPath("$.note.coding_language").value("Java"));

        Note savedNote = noteRepository.findAll().get(0);
        assertThat(savedNote.getSubject()).isEqualTo("DSA");
    }

    @Test
    void halfNoteIsNotSaved() throws Exception {
        String body = toJson(Map.of(
                "title", "Two Sum",
                "raw_input", "Find a pair",
                "generated_json", Map.of("title", "Two Sum", "brute_force", Map.of("code", "int a;"))
        ));

        mockMvc.perform(postJson("/api/notes", tokenA, body)).andExpect(status().isBadRequest());

        assertThat(noteRepository.count()).isEqualTo(0);
    }

    // ----- Generate and regenerate -----

    @Test
    void generateUsesProfileSettingsIfRequestHasNone() throws Exception {
        updateProfile("Python", "visual", "Keep formulas first").andExpect(status().isOk());

        mockMvc.perform(postJson("/api/notes/generate", tokenA, toJson(Map.of("raw_input", "Two sum problem"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.meta.style").value("visual"))
                .andExpect(jsonPath("$.meta.coding_language").value("Python"))
                .andExpect(jsonPath("$.meta.media_attached").value(false))
                .andExpect(jsonPath("$.meta.subject").doesNotExist())
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"));

        verify(geminiService).generateStructuredNote(
                "Two sum problem", "visual", "Python", "Keep formulas first", null, null);
    }

    @Test
    void generateFromMediaSendsImageToGemini() throws Exception {
        byte[] imageBytes = {1, 2, 3, 4};
        MockMultipartFile image = new MockMultipartFile("image", "problem.png", "image/png", imageBytes);

        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .file(image)
                        .param("raw_input", "Solve this")
                        .header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.meta.media_attached").value(true))
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"));

        verify(geminiService).generateStructuredNote(
                "Solve this", "cheat_sheet", "Java", "", imageBytes, "image/png");
    }

    @Test
    void generateFromMediaAlsoWorksWithOnlyText() throws Exception {
        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .param("raw_input", "Two sum problem")
                        .header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.media_attached").value(false));
    }

    @Test
    void generateFromMediaRejectsWrongFileTypeAndEmptyInput() throws Exception {
        MockMultipartFile gif = new MockMultipartFile("image", "bad.gif", "image/gif", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .file(gif)
                        .header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(multipart("/api/notes/generate-from-media")
                        .param("raw_input", "  ")
                        .header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void regenerateChangesStyleAndContent() throws Exception {
        String noteId = saveNote(tokenA, "Old Title", List.of("arrays"));
        String body = toJson(Map.of("style", "visual", "coding_language", "Java"));

        mockMvc.perform(postJson("/api/notes/" + noteId + "/regenerate", tokenA, body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.model").value(MODEL))
                .andExpect(jsonPath("$.note.title").value("Two Sum HashMap"))
                .andExpect(jsonPath("$.note.style").value("visual"))
                .andExpect(jsonPath("$.note.tags.length()").value(2));
    }

    @Test
    void regenerateKeepsTheOldNoteIfGeminiFails() throws Exception {
        String noteId = saveNote(tokenA, "Old Title", List.of("arrays"));
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, "Half note"));

        mockMvc.perform(postJson("/api/notes/" + noteId + "/regenerate", tokenA, "{\"style\":\"visual\"}"))
                .andExpect(status().isBadGateway());

        Note note = noteRepository.findAll().get(0);
        assertThat(note.getTitle()).isEqualTo("Old Title");
        assertThat(note.getStyle()).isEqualTo("cheat_sheet");
    }

    // ----- Profile -----

    @Test
    void profileCanBeUpdated() throws Exception {
        updateProfile("Python", "visual", "Keep formulas first")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.coding_language").value("Python"))
                .andExpect(jsonPath("$.user.default_style").value("visual"))
                .andExpect(jsonPath("$.custom_instructions").value("Keep formulas first"));
    }

    @Test
    void cloneStyleReturnsCustomInstructions() throws Exception {
        String body = toJson(Map.of("sample_note", "- Pattern: Two Pointers\n- Edge case: empty array"));

        mockMvc.perform(postJson("/api/profile/clone-style", tokenA, body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.custom_instructions").value("Use crisp bullets.\nAlways show edge cases."));
    }

    // ----- Helper methods -----

    private String registerAndGetToken(String name, String email) throws Exception {
        String body = toJson(Map.of("name", name, "email", email, "password", "password123"));
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return "Bearer " + readJson(result).get("token").asText();
    }

    /** Saves a note through the API and returns its id. */
    private String saveNote(String token, String title, List<String> tags) throws Exception {
        String body = toJson(Map.of(
                "style", "cheat_sheet",
                "coding_language", "Java",
                "title", title,
                "raw_input", "Rough text",
                "generated_json", TestNotes.fullNote(title, "Array", tags),
                "tags", tags
        ));
        MvcResult result = mockMvc.perform(postJson("/api/notes", token, body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        return readJson(result).get("note").get("id").asText();
    }

    /** Saves a note directly in the database, so the test can choose the subject and the age. */
    private Note saveNoteInDatabase(String email, String subject, String title, int daysOld) throws Exception {
        Note note = new Note();
        note.setUser(findUser(email));
        note.setSubject(subject);
        note.setTitle(title);
        note.setCodingLanguage("Java");
        note.setRawInput("Rough text");
        note.setGeneratedJson(toJson(TestNotes.fullNote(title, "Array", List.of("tag1"))));
        note.setTags(toJson(List.of("tag1")));
        note.setCreatedAt(Instant.now().minus(daysOld, ChronoUnit.DAYS));
        return noteRepository.save(note);
    }

    private void saveNotesOfDifferentAges() throws Exception {
        saveNoteInDatabase(EMAIL_A, "DSA", "3 Days Old", 3);
        saveNoteInDatabase(EMAIL_A, "DSA", "15 Days Old", 15);
        saveNoteInDatabase(EMAIL_A, "DSA", "45 Days Old", 45);
        saveNoteInDatabase(EMAIL_A, "DSA", "90 Days Old", 90);
        saveNoteInDatabase(EMAIL_B, "DSA", "User B Recent", 1);
    }

    private ResultActions updateProfile(String language, String style, String instructions) throws Exception {
        return mockMvc.perform(put("/api/profile")
                .header(HttpHeaders.AUTHORIZATION, tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                        "coding_language", language,
                        "default_style", style,
                        "custom_instructions", instructions
                ))));
    }

    /** User A must see exactly this number of notes. */
    private ResultActions expectNoteCount(String url, int count) throws Exception {
        return mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes.length()").value(count));
    }

    /** Delete, revise and regenerate must all return 404. */
    private void expectNoteIsNotFound(String noteId, String token) throws Exception {
        List<MockHttpServletRequestBuilder> requests = List.of(
                delete("/api/notes/" + noteId).header(HttpHeaders.AUTHORIZATION, token),
                patch("/api/notes/" + noteId + "/revise").header(HttpHeaders.AUTHORIZATION, token),
                postJson("/api/notes/" + noteId + "/regenerate", token, "{\"style\":\"visual\"}")
        );
        for (MockHttpServletRequestBuilder request : requests) {
            mockMvc.perform(request)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
    }

    private MockHttpServletRequestBuilder postJson(String url, String token, String body) {
        return post(url)
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email).orElseThrow();
    }

    private String toJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}

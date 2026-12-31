package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.entity.Note;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests the categories: saving, counting, filtering and changing them, with two users. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NoteCategoryTest {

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
    }

    // ----- Setting the category -----

    @Test
    void savedNoteGetsItsCategory() throws Exception {
        saveThroughApi("Stack").andExpect(jsonPath("$.note.category").value("Stack"));

        assertThat(noteRepository.findAll().get(0).getCategory()).isEqualTo("Stack");
    }

    @Test
    void unknownOrMissingCategoryIsSavedAsOthers() throws Exception {
        saveThroughApi("Magic").andExpect(jsonPath("$.note.category").value("Others"));
        saveThroughApi(null).andExpect(jsonPath("$.note.category").value("Others"));

        for (Note note : noteRepository.findAll()) {
            assertThat(note.getCategory()).isEqualTo("Others");
        }
    }

    @Test
    void regenerateSetsTheCategoryAgain() throws Exception {
        Note note = saveNote(EMAIL_A, "Stack", 1);
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenReturn(new GeminiService.GeneratedNoteResult(
                        "model", TestNotes.fullNote("New title", "Hashing", List.of())));

        mockMvc.perform(post("/api/notes/" + note.getId() + "/regenerate")
                        .header(HttpHeaders.AUTHORIZATION, tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"style\":\"visual\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note.category").value("Hashing"));

        assertThat(noteRepository.findAll().get(0).getCategory()).isEqualTo("Hashing");
    }

    // ----- Counting and filtering -----

    @Test
    void categoriesAreCountedBiggestFirstWithoutEmptyOnes() throws Exception {
        saveNote(EMAIL_A, "Array", 1);
        saveNote(EMAIL_A, "Stack", 1);
        saveNote(EMAIL_A, "Stack", 40);

        getAsUserA("/api/notes/categories")
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].category").value("Stack"))
                .andExpect(jsonPath("$[0].count").value(2))
                .andExpect(jsonPath("$[1].category").value("Array"))
                .andExpect(jsonPath("$[1].count").value(1));

        getAsUserA("/api/notes/categories?days=7")
                .andExpect(jsonPath("$[0].count").value(1))
                .andExpect(jsonPath("$[1].count").value(1));
    }

    @Test
    void categoryWorksTogetherWithDaysTagAndSearch() throws Exception {
        Note recentStack = saveNote(EMAIL_A, "Stack", 3);
        saveNote(EMAIL_A, "Stack", 20);
        saveNote(EMAIL_A, "Array", 3);

        expectNoteCount("/api/notes?category=Stack", 2);
        expectNoteCount("/api/notes?category=Stack&days=7", 1)
                .andExpect(jsonPath("$.notes[0].id").value(recentStack.getId().toString()));
        expectNoteCount("/api/notes?category=Stack&days=7&tag=stack-tag&search=stack", 1);
        expectNoteCount("/api/notes?category=Stack&days=7&tag=array-tag", 0);
        expectNoteCount("/api/notes?category=Stack&search=array", 0);
        expectNoteCount("/api/notes?category=Heap", 0);
    }

    @Test
    void availableTagsBelongToTheSelectedCategory() throws Exception {
        saveNote(EMAIL_A, "Stack", 1);
        saveNote(EMAIL_A, "Array", 1);

        getAsUserA("/api/notes?category=Stack")
                .andExpect(jsonPath("$.available_tags.length()").value(1))
                .andExpect(jsonPath("$.available_tags[0]").value("stack-tag"));
    }

    @Test
    void deckCanBeFilteredByCategoryAndDays() throws Exception {
        saveNote(EMAIL_A, "Stack", 50);
        saveNote(EMAIL_A, "Stack", 40);
        Note array = saveNote(EMAIL_A, "Array", 3);
        saveNote(EMAIL_A, "Array", 30);

        // The limit counts only the notes of the category
        getAsUserA("/api/notes/revision-deck?limit=1&category=Array&days=7")
                .andExpect(jsonPath("$.total_in_deck").value(1))
                .andExpect(jsonPath("$.notes[0].id").value(array.getId().toString()));
        getAsUserA("/api/notes/revision-deck?limit=1&category=Stack")
                .andExpect(jsonPath("$.total_in_deck").value(1));
        getAsUserA("/api/notes/revision-deck?limit=50&category=Array")
                .andExpect(jsonPath("$.total_in_deck").value(2));
    }

    @Test
    void daysAreCountedFromTheDayTheProblemWasSolved() throws Exception {
        Note solvedLongAgo = saveNote(EMAIL_A, "Stack", 1);
        solvedLongAgo.setSolvedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        noteRepository.save(solvedLongAgo);
        Note solvedRecently = saveNote(EMAIL_A, "Array", 50);
        solvedRecently.setSolvedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        noteRepository.save(solvedRecently);

        expectNoteCount("/api/notes?days=7", 1).andExpect(jsonPath("$.notes[0].category").value("Array"));
        expectNoteCount("/api/notes?days=30", 2);
        getAsUserA("/api/notes/categories?days=7")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("Array"));
        getAsUserA("/api/notes/revision-deck?days=7")
                .andExpect(jsonPath("$.total_in_deck").value(1))
                .andExpect(jsonPath("$.notes[0].solved_at").isNotEmpty());
    }

    // ----- Old notes -----

    @Test
    void oldNoteOpensAndHasACategoryEverywhere() throws Exception {
        saveOldNote("DSA");

        expectNoteCount("/api/notes?category=Stack", 1)
                .andExpect(jsonPath("$.notes[0].category").value("Stack"))
                .andExpect(jsonPath("$.notes[0].generated_json.code_or_example").isNotEmpty())
                .andExpect(jsonPath("$.notes[0].generated_json.optimal").isEmpty());
        getAsUserA("/api/notes/categories").andExpect(jsonPath("$[0].category").value("Stack"));
        getAsUserA("/api/notes/revision-deck?category=Stack").andExpect(jsonPath("$.total_in_deck").value(1));
    }

    @Test
    void notesOfOtherSubjectsAreNotCounted() throws Exception {
        saveOldNote("Old Subject");

        getAsUserA("/api/notes/categories").andExpect(jsonPath("$.length()").value(0));
    }

    // ----- Changing the category -----

    @Test
    void userCanChangeTheCategory() throws Exception {
        Note note = saveNote(EMAIL_A, "Stack", 1);

        changeCategory(note, "Recursion & Backtracking", tokenA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.note.category").value("Recursion & Backtracking"));

        getAsUserA("/api/notes/categories")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("Recursion & Backtracking"));
    }

    @Test
    void wrongCategoryReturns400AndChangesNothing() throws Exception {
        Note note = saveNote(EMAIL_A, "Stack", 1);

        changeCategory(note, "Magic", tokenA).andExpect(status().isBadRequest());
        changeCategory(note, "", tokenA).andExpect(status().isBadRequest());

        assertThat(noteRepository.findAll().get(0).getCategory()).isEqualTo("Stack");
    }

    @Test
    void otherUserCannotSeeOrChangeCategories() throws Exception {
        Note noteOfA = saveNote(EMAIL_A, "Stack", 1);
        saveNote(EMAIL_B, "Graph", 1);

        mockMvc.perform(get("/api/notes/categories").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("Graph"));
        mockMvc.perform(get("/api/notes?category=Stack").header(HttpHeaders.AUTHORIZATION, tokenB))
                .andExpect(jsonPath("$.notes.length()").value(0));

        changeCategory(noteOfA, "Array", tokenB).andExpect(status().isNotFound());
        getAsUserA("/api/notes/categories").andExpect(jsonPath("$[0].category").value("Stack"));
    }

    // ----- Helper methods -----

    private String registerAndGetToken(String name, String email) throws Exception {
        String body = toJson(Map.of("name", name, "email", email, "password", "password123"));
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return "Bearer " + json.get("token").asText();
    }

    private ResultActions saveThroughApi(String category) throws Exception {
        String body = toJson(Map.of(
                "title", "Title",
                "raw_input", "Rough text",
                "generated_json", TestNotes.fullNote("Title", category, List.of())
        ));
        return mockMvc.perform(post("/api/notes")
                        .header(HttpHeaders.AUTHORIZATION, tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    /** Saves a note directly in the database. A Stack note has the title "Stack note" and the tag "stack-tag". */
    private Note saveNote(String email, String category, int daysOld) throws Exception {
        String title = category + " note";
        List<String> tags = List.of(category.toLowerCase() + "-tag");

        Note note = newNote(email, title, toJson(TestNotes.fullNote(title, category, tags)));
        note.setCategory(category);
        note.setTags(toJson(tags));
        note.setCreatedAt(Instant.now().minus(daysOld, ChronoUnit.DAYS));
        return noteRepository.save(note);
    }

    /** An old note has the old JSON format and no category. */
    private void saveOldNote(String subject) {
        Note note = newNote(EMAIL_A, "Next Greater Element", TestNotes.OLD_NOTE_JSON);
        note.setSubject(subject);
        noteRepository.save(note);
    }

    private Note newNote(String email, String title, String generatedJson) {
        Note note = new Note();
        note.setUser(userRepository.findByEmailIgnoreCase(email).orElseThrow());
        note.setTitle(title);
        note.setRawInput("Rough text");
        note.setGeneratedJson(generatedJson);
        return note;
    }

    private ResultActions getAsUserA(String url) throws Exception {
        return mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, tokenA))
                .andExpect(status().isOk());
    }

    private ResultActions expectNoteCount(String url, int count) throws Exception {
        return getAsUserA(url).andExpect(jsonPath("$.notes.length()").value(count));
    }

    private ResultActions changeCategory(Note note, String category, String token) throws Exception {
        return mockMvc.perform(patch("/api/notes/" + note.getId() + "/category")
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("category", category))));
    }

    private String toJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}

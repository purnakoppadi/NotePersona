package com.notepersona;

import com.notepersona.client.CodeChefClient;
import com.notepersona.client.GeeksForGeeksClient;
import com.notepersona.client.LeetCodeClient;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.SaveNoteRequest;
import com.notepersona.entity.Note;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.entity.User;
import com.notepersona.enums.NoteStatus;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.repository.NoteRepository;
import com.notepersona.repository.SolvedProblemRepository;
import com.notepersona.repository.UserRepository;
import com.notepersona.service.AutoNoteService;
import com.notepersona.service.GeminiService;
import com.notepersona.service.NoteService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests writing notes in the background, with a fake Gemini and fake platforms. */
@SpringBootTest
@ActiveProfiles("test")
class AutoNoteServiceTest {

    @Autowired
    private AutoNoteService autoNoteService;

    @Autowired
    private ThreadPoolTaskExecutor noteExecutor;

    @Autowired
    private NoteService noteService;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private SolvedProblemRepository problemRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private LeetCodeClient leetCodeClient;

    @MockitoBean
    private GeeksForGeeksClient geeksForGeeksClient;

    @MockitoBean
    private CodeChefClient codeChefClient;

    @MockitoBean
    private GeminiService geminiService;

    private User user;

    @BeforeEach
    void setUp() {
        deleteEverything();
        when(leetCodeClient.getPlatform()).thenReturn(Platform.LEETCODE);
        when(leetCodeClient.fetchDetails(any()))
                .thenReturn(new ProblemDetailsDto(null, "Find two numbers, n <= 10^5.", "Easy", List.of("Array", "Hash Table")));

        user = new User();
        user.setName("Asha");
        user.setEmail("asha@example.com");
        user.setPasswordHash("hash");
        user.setCodingLanguage("Python");
        userRepository.save(user);
    }

    @AfterEach
    void deleteEverything() {
        noteRepository.deleteAll();
        problemRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void writesANoteForAWaitingProblem() {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        geminiWrites("Hashing");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        Note note = noteRepository.findAll().get(0);
        assertThat(reload(problem).getNoteId()).isEqualTo(note.getId());
        assertThat(reload(problem).getTopics()).isEqualTo("Array, Hash Table");
        assertThat(note.getCategory()).isEqualTo("Hashing");
        assertThat(note.getCodingLanguage()).isEqualTo("Python");
        assertThat(note.getPlatform()).isEqualTo(Platform.LEETCODE);
        assertThat(note.getProblemUrl()).isEqualTo(problem.getUrl());
        assertThat(note.getDifficulty()).isEqualTo("Easy");
        assertThat(note.getSolvedAt()).isCloseTo(problem.getSolvedAt(), within(1, ChronoUnit.SECONDS));
        assertThat(note.getRawInput()).contains("Problem: Title of two-sum", "Find two numbers, n <= 10^5.");
    }

    @Test
    void onlyWaitingProblemsGetANote() {
        SolvedProblem waiting = saveProblem("a", NoteStatus.PENDING, 1);
        SolvedProblem notRequested = saveProblem("b", NoteStatus.NOT_REQUESTED, 2);
        geminiWrites("Array");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(waiting, NoteStatus.READY);

        assertThat(reload(notRequested).getNoteStatus()).isEqualTo(NoteStatus.NOT_REQUESTED);
        assertThat(noteRepository.count()).isEqualTo(1);
    }

    @Test
    void noteSaysClearlyThatTheStatementWasMissing() {
        SolvedProblem problem = saveProblem("premium", NoteStatus.PENDING, 1);
        when(leetCodeClient.fetchDetails(any())).thenReturn(new ProblemDetailsDto(null, "", "Hard", List.of("Tree")));
        geminiWrites("Tree");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        Note note = noteRepository.findAll().get(0);
        assertThat(note.getGeneratedJson())
                .contains("The problem statement was not available. This note was written from the title and tags only.");
        assertThat(note.getRawInput()).contains("There is no problem statement.");
    }

    @Test
    void savedTagsAreUsedIfThePlatformSendsNone() {
        SolvedProblem problem = saveProblem("watermelon", NoteStatus.PENDING, 1);
        problem.setTopics("math, greedy"); // Codeforces sends the tags together with the solved problem
        problemRepository.save(problem);
        when(leetCodeClient.fetchDetails(any())).thenReturn(new ProblemDetailsDto(null, "", null, List.of()));
        geminiWrites("Math");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        Note note = noteRepository.findAll().get(0);
        assertThat(reload(problem).getTopics()).isEqualTo("math, greedy");
        assertThat(note.getRawInput()).contains("Topics: math, greedy");
        assertThat(note.getGeneratedJson()).contains("This note was written from the title and tags only.");
    }

    @Test
    void noteWithoutStatementAndTagsSaysThatOnlyTheTitleWasUsed() {
        SolvedProblem problem = saveProblem("DBLSCAN", NoteStatus.PENDING, 1);
        when(leetCodeClient.fetchDetails(any())).thenReturn(new ProblemDetailsDto(null, "", null, List.of()));
        geminiWrites("Array");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        Note note = noteRepository.findAll().get(0);
        assertThat(note.getRawInput()).contains("Topics: unknown");
        assertThat(note.getGeneratedJson())
                .contains("The problem statement was not available. This note was written from the title only.");
    }

    @Test
    void theHintIsNotRepeatedIfGeminiAlreadyWroteIt() {
        String hint = "The problem statement was not available. This note was written from the title and tags only.";
        SolvedProblem problem = saveProblem("premium", NoteStatus.PENDING, 1);
        when(leetCodeClient.fetchDetails(any())).thenReturn(new ProblemDetailsDto(null, "", "Hard", List.of("Tree")));
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenReturn(new GeminiService.GeneratedNoteResult("model", TestNotes
                        .fullNote("Premium", "Tree", List.of()).withProblemSummary(hint + " Count the nodes.")));

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        assertThat(noteRepository.findAll().get(0).getGeneratedJson()).containsOnlyOnce(hint);
    }

    @Test
    void stopsAndKeepsWaitingIfGeminiIsBusy() throws Exception {
        for (HttpStatus busy : List.of(HttpStatus.TOO_MANY_REQUESTS, HttpStatus.SERVICE_UNAVAILABLE)) {
            problemRepository.deleteAll();
            clearInvocations(geminiService);
            SolvedProblem first = saveProblem("first", NoteStatus.PENDING, 1);
            SolvedProblem second = saveProblem("second", NoteStatus.PENDING, 2);
            geminiFails(busy, "busy");

            autoNoteService.createPendingNotes(user.getId());
            waitForBackgroundWork();

            // One try only: the second problem is not even started
            verify(geminiService, times(1)).generateStructuredNote(any(), any(), any(), any(), any(), any());
            assertThat(reload(first).getNoteStatus()).isEqualTo(NoteStatus.PENDING);
            assertThat(reload(second).getNoteStatus()).isEqualTo(NoteStatus.PENDING);
        }
    }

    @Test
    void otherErrorsAreSavedAndTheNextProblemContinues() {
        SolvedProblem first = saveProblem("first", NoteStatus.PENDING, 1);
        SolvedProblem second = saveProblem("second", NoteStatus.PENDING, 2);
        geminiFails(HttpStatus.BAD_GATEWAY, "Gemini returned a half note");

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(second, NoteStatus.FAILED);

        assertThat(reload(first).getNoteStatus()).isEqualTo(NoteStatus.FAILED);
        assertThat(reload(first).getError()).isEqualTo("Gemini returned a half note");
        assertThat(noteRepository.count()).isEqualTo(0);
        verify(geminiService, times(2)).generateStructuredNote(any(), any(), any(), any(), any(), any());
    }

    @Test
    void platformThatIsDownDoesNotLookLikeABusyGemini() {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        when(leetCodeClient.fetchDetails(any()))
                .thenThrow(new ExternalServiceException(HttpStatus.BAD_GATEWAY, "LeetCode is not responding"));

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.FAILED);

        assertThat(reload(problem).getError()).isEqualTo("LeetCode is not responding");
    }

    @Test
    void noNoteIsSavedIfThePlatformWasRemovedInTheMeantime() throws Exception {
        saveProblem("two-sum", NoteStatus.PENDING, 1);
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any())).thenAnswer(call -> {
            // Another request deletes the problem while Gemini is still writing
            CompletableFuture.runAsync(() -> problemRepository.deleteAll()).join();
            return new GeminiService.GeneratedNoteResult("model", TestNotes.fullNote("Two Sum", "Array", List.of()));
        });

        autoNoteService.createPendingNotes(user.getId());
        waitForBackgroundWork();

        verify(geminiService).generateStructuredNote(any(), any(), any(), any(), any(), any());
        assertThat(noteRepository.count()).isEqualTo(0);
    }

    @Test
    void aNoteThatAnotherServerAlreadyWroteIsNotWrittenAgain() throws Exception {
        saveProblem("first", NoteStatus.PENDING, 1);
        SolvedProblem second = saveProblem("second", NoteStatus.PENDING, 2);
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any())).thenAnswer(call -> {
            second.setNoteStatus(NoteStatus.READY);
            CompletableFuture.runAsync(() -> problemRepository.save(second)).join();
            return new GeminiService.GeneratedNoteResult("model", TestNotes.fullNote("Two Sum", "Array", List.of()));
        });

        autoNoteService.createPendingNotes(user.getId());
        waitForBackgroundWork();

        verify(geminiService, times(1)).generateStructuredNote(any(), any(), any(), any(), any(), any());
        assertThat(noteRepository.count()).isEqualTo(1);
    }

    @Test
    void aNoteThatAnotherServerWroteInTheMeantimeIsNotSavedAgain() throws Exception {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any())).thenAnswer(call -> {
            // The other server is faster and finishes the same note first
            SolvedProblem copy = reload(problem);
            copy.setNoteStatus(NoteStatus.READY);
            CompletableFuture.runAsync(() -> problemRepository.save(copy)).join();
            return new GeminiService.GeneratedNoteResult("model", TestNotes.fullNote("Two Sum", "Array", List.of()));
        });

        autoNoteService.createPendingNotes(user.getId());
        waitForBackgroundWork();

        verify(geminiService).generateStructuredNote(any(), any(), any(), any(), any(), any());
        assertThat(noteRepository.count()).isEqualTo(0);
        assertThat(reload(problem).getNoteStatus()).isEqualTo(NoteStatus.READY);
    }

    @Test
    void serversThatFinishAtTheSameMomentSaveOnlyOneNote() {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        SaveNoteRequest note = new SaveNoteRequest("cheat_sheet", "Java", "Two Sum", "Rough text",
                TestNotes.fullNote("Two Sum", "Array", List.of()), List.of());

        List<CompletableFuture<Void>> servers = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            SolvedProblem copy = reload(problem);
            servers.add(CompletableFuture.runAsync(() -> noteService.saveProblemNote(user.getId(), copy, note)));
        }
        servers.forEach(CompletableFuture::join);

        assertThat(noteRepository.count()).isEqualTo(1);
        assertThat(reload(problem).getNoteId()).isEqualTo(noteRepository.findAll().get(0).getId());
    }

    @Test
    void deletingTheNoteSetsTheProblemBack() {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        geminiWrites("Array");
        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        noteService.deleteNote(user.getId(), reload(problem).getNoteId());

        assertThat(reload(problem).getNoteStatus()).isEqualTo(NoteStatus.NOT_REQUESTED);
        assertThat(reload(problem).getNoteId()).isNull();
    }

    @Test
    void notesAreWrittenOnTheBackgroundThread() {
        SolvedProblem problem = saveProblem("two-sum", NoteStatus.PENDING, 1);
        List<String> threadNames = new CopyOnWriteArrayList<>();
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any())).thenAnswer(call -> {
            threadNames.add(Thread.currentThread().getName());
            return new GeminiService.GeneratedNoteResult("model", TestNotes.fullNote("Two Sum", "Array", List.of()));
        });

        autoNoteService.createPendingNotes(user.getId());
        waitForStatus(problem, NoteStatus.READY);

        assertThat(threadNames).containsExactly("auto-note-1");
    }

    // ----- Helper methods -----

    private SolvedProblem saveProblem(String slug, NoteStatus noteStatus, int hoursAgo) {
        SolvedProblem problem = new SolvedProblem();
        problem.setUser(user);
        problem.setPlatform(Platform.LEETCODE);
        problem.setSlug(slug);
        problem.setTitle("Title of " + slug);
        problem.setUrl("https://leetcode.com/problems/" + slug + "/");
        problem.setSolvedAt(Instant.now().minus(hoursAgo, ChronoUnit.HOURS));
        problem.setNoteStatus(noteStatus);
        return problemRepository.save(problem);
    }

    private void geminiWrites(String category) {
        when(geminiService.generateStructuredNote(any(), any(), any(), any(), any(), any()))
                .thenReturn(new GeminiService.GeneratedNoteResult(
                        "model", TestNotes.fullNote("Two Sum", category, List.of("arrays"))));
    }

    private void geminiFails(HttpStatus status, String message) {
        doThrow(new ExternalServiceException(status, message))
                .when(geminiService).generateStructuredNote(any(), any(), any(), any(), any(), any());
    }

    private SolvedProblem reload(SolvedProblem problem) {
        return problemRepository.findById(problem.getId()).orElseThrow();
    }

    /** Notes are written on one thread. When this empty task is done, all work before it is done too. */
    private void waitForBackgroundWork() throws Exception {
        noteExecutor.submit(() -> { }).get(10, TimeUnit.SECONDS);
    }

    /** The note is written on another thread, so the test has to wait for it. */
    private void waitForStatus(SolvedProblem problem, NoteStatus expected) {
        await().untilAsserted(() -> assertThat(reload(problem).getNoteStatus()).isEqualTo(expected));
    }
}

package com.notepersona.service;

import com.notepersona.client.PlatformClient;
import com.notepersona.dto.GenerateNoteRequest;
import com.notepersona.dto.GenerateNoteResponse;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.SaveNoteRequest;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.NoteStatus;
import com.notepersona.exception.ApiException;
import com.notepersona.repository.SolvedProblemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Writes the notes for solved problems in the background, one note at a time. */
@Service
public class AutoNoteService {

    private static final Logger log = LoggerFactory.getLogger(AutoNoteService.class);

    private final SolvedProblemRepository problemRepository;
    private final List<PlatformClient> clients;
    private final NoteService noteService;

    public AutoNoteService(
            SolvedProblemRepository problemRepository,
            List<PlatformClient> clients,
            NoteService noteService
    ) {
        this.problemRepository = problemRepository;
        this.clients = clients;
        this.noteService = noteService;
    }

    /** Writes all waiting notes of one user. If Gemini is busy, the rest waits for the next sync. */
    @Async("noteExecutor")
    public void createPendingNotes(UUID userId) {
        List<SolvedProblem> waiting = problemRepository
                .findAllByUserIdAndNoteStatusOrderBySolvedAtDesc(userId, NoteStatus.PENDING);

        for (SolvedProblem problem : waiting) {
            try {
                createNote(userId, problem);
            } catch (ApiException ex) {
                if (isGeminiBusy(ex)) {
                    return;
                }
                markFailed(problem, ex.getMessage());
            } catch (RuntimeException ex) {
                log.error("Could not write a note for {}", problem.getSlug(), ex);
                markFailed(problem, "Something went wrong. Please try again.");
            }
        }
    }

    private void createNote(UUID userId, SolvedProblem problem) {
        if (!isStillWaiting(problem)) {
            return;
        }
        ProblemDetailsDto details = PlatformClient.find(clients, problem.getPlatform()).fetchDetails(problem);
        addDetails(problem, details);

        // The style, the language and the custom instructions come from the user profile
        String rawInput = buildRawInput(problem, details.statement());
        GenerateNoteResponse answer = noteService.generateNote(
                userId, new GenerateNoteRequest(rawInput, null, null, null));

        GeneratedNoteDto content = answer.note();
        if (details.statement().isBlank()) {
            content = addNoStatementText(content, noStatementText(problem));
        }
        // Gemini needs some time, so we check again before we save
        if (isStillWaiting(problem)) {
            noteService.saveProblemNote(userId, problem, new SaveNoteRequest(answer.meta().style(),
                    answer.meta().codingLanguage(), content.title(), rawInput, content, content.tags()));
        }
    }

    private void addDetails(SolvedProblem problem, ProblemDetailsDto details) {
        if (details.title() != null) {
            problem.setTitle(details.title());
        }
        if (details.difficulty() != null) {
            problem.setDifficulty(details.difficulty());
        }
        if (!details.topics().isEmpty()) {
            problem.setTopics(String.join(", ", details.topics()));
        }
    }

    /** The text for Gemini. It is also saved in the note, so "Regenerate" works later. */
    private String buildRawInput(SolvedProblem problem, String statement) {
        String difficulty = problem.getDifficulty() == null ? "unknown" : problem.getDifficulty();
        String topics = hasTopics(problem) ? problem.getTopics() : "unknown";
        String text = "Problem: " + problem.getTitle()
                + "\nPlatform: " + problem.getPlatform().getDisplayName()
                + "\nLink: " + problem.getUrl()
                + "\nDifficulty: " + difficulty
                + "\nTopics: " + topics;
        if (statement.isBlank()) {
            return text + "\n\nThere is no problem statement. Write the note only from the information above,"
                    + " and start problem_summary with: " + noStatementText(problem);
        }
        return text + "\n\nProblem statement:\n" + statement;
    }

    /** The user must know that the note was written with less information. */
    private String noStatementText(SolvedProblem problem) {
        return "The problem statement was not available. This note was written from the title "
                + (hasTopics(problem) ? "and tags only." : "only.");
    }

    /** Gemini is asked to start with this text. We only add it if Gemini forgot it. */
    private GeneratedNoteDto addNoStatementText(GeneratedNoteDto content, String text) {
        if (content.problemSummary().startsWith(text)) {
            return content;
        }
        return content.withProblemSummary(text + "\n" + content.problemSummary());
    }

    private boolean hasTopics(SolvedProblem problem) {
        return problem.getTopics() != null && !problem.getTopics().isBlank();
    }

    /** 429 = too many requests, 503 = Gemini is busy or has no API key. */
    private boolean isGeminiBusy(ApiException ex) {
        return ex.getStatus() == HttpStatus.TOO_MANY_REQUESTS || ex.getStatus() == HttpStatus.SERVICE_UNAVAILABLE;
    }

    private void markFailed(SolvedProblem problem, String reason) {
        if (!isStillWaiting(problem)) {
            return;
        }
        problem.setNoteStatus(NoteStatus.FAILED);
        problem.setNoteId(null);
        problem.setError(reason.length() > 500 ? reason.substring(0, 500) : reason);
        problemRepository.save(problem);
    }

    /** While we work on the list, the user can remove the platform, or another server can write the note. */
    private boolean isStillWaiting(SolvedProblem problem) {
        SolvedProblem current = problemRepository.findById(problem.getId()).orElse(null);
        return current != null && current.getNoteStatus() == NoteStatus.PENDING;
    }
}

package com.notepersona.controller;

import com.notepersona.dto.CategoryCountDto;
import com.notepersona.dto.ChangeCategoryRequest;
import com.notepersona.dto.DeleteNoteResponse;
import com.notepersona.dto.GenerateNoteRequest;
import com.notepersona.dto.GenerateNoteResponse;
import com.notepersona.dto.NoteActionResponse;
import com.notepersona.dto.NoteMetaResponse;
import com.notepersona.dto.NotesListResponse;
import com.notepersona.dto.RegenerateNoteRequest;
import com.notepersona.dto.RegenerateNoteResponse;
import com.notepersona.dto.RevisionDeckResponse;
import com.notepersona.dto.SaveNoteRequest;
import com.notepersona.security.UserPrincipal;
import com.notepersona.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/** Receives all /api/notes requests and passes them to NoteService. */
@RestController
@RequestMapping("/api/notes")
public class NotesController {

    private final NoteService noteService;

    public NotesController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/meta")
    public NoteMetaResponse meta() {
        return noteService.getMeta();
    }

    @PostMapping("/generate")
    public GenerateNoteResponse generateNote(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GenerateNoteRequest request
    ) {
        return noteService.generateNote(principal.userId(), request);
    }

    @PostMapping(value = "/generate-from-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public GenerateNoteResponse generateNoteFromMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "raw_input", required = false) String rawInput,
            @RequestParam(value = "style", required = false) String style,
            @RequestParam(value = "coding_language", required = false) String codingLanguage,
            @RequestParam(value = "custom_instructions", required = false) String customInstructions
    ) {
        GenerateNoteRequest request = new GenerateNoteRequest(rawInput, style, codingLanguage, customInstructions);
        return noteService.generateNoteFromMedia(principal.userId(), request, image);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteActionResponse saveNote(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SaveNoteRequest request
    ) {
        return new NoteActionResponse(true, noteService.saveNote(principal.userId(), request));
    }

    @GetMapping
    public NotesListResponse listNotes(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "days", required = false) Integer days
    ) {
        return noteService.listNotes(principal.userId(), category, tag, search, days);
    }

    @GetMapping("/categories")
    public List<CategoryCountDto> countCategories(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "days", required = false) Integer days
    ) {
        return noteService.countCategories(principal.userId(), days);
    }

    @PatchMapping("/{id}/category")
    public NoteActionResponse changeCategory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody ChangeCategoryRequest request
    ) {
        return new NoteActionResponse(true, noteService.changeCategory(principal.userId(), id, request.category()));
    }

    @DeleteMapping("/{id}")
    public DeleteNoteResponse deleteNote(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        noteService.deleteNote(principal.userId(), id);
        return new DeleteNoteResponse(true, id);
    }

    @PostMapping("/{id}/regenerate")
    public RegenerateNoteResponse regenerateNote(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody RegenerateNoteRequest request
    ) {
        return noteService.regenerateNote(principal.userId(), id, request);
    }

    @GetMapping("/revision-deck")
    public RevisionDeckResponse getRevisionDeck(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "limit", required = false) Integer limit,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "days", required = false) Integer days
    ) {
        return noteService.getRevisionDeck(principal.userId(), limit, category, days);
    }

    @PatchMapping("/{id}/revise")
    public NoteActionResponse markRevised(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id
    ) {
        return new NoteActionResponse(true, noteService.markRevised(principal.userId(), id));
    }
}

package com.notepersona;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.dto.GeneratedNoteDto;
import com.notepersona.dto.NoteRecordDto;
import com.notepersona.entity.Note;
import com.notepersona.entity.User;
import com.notepersona.mapper.NoteMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests that old notes still open and get a category, without a database. */
class NoteMapperTest {

    private final NoteMapper noteMapper = new NoteMapper(new ObjectMapper());

    @Test
    void oldNoteKeepsItsOldFields() {
        Note note = noteWithJson(TestNotes.OLD_NOTE_JSON);

        NoteRecordDto dto = noteMapper.toRecordDto(note);
        GeneratedNoteDto content = dto.generatedJson();

        assertThat(dto.category()).isEqualTo("Stack");
        assertThat(content.keyFormulaOrApproach()).isEqualTo("Pop while the new element is greater.");
        assertThat(content.timeSpaceComplexity()).isEqualTo("O(N) time, O(N) space");
        assertThat(content.codeOrExample()).startsWith("int[] nextGreater");
        assertThat(content.optimal()).isNull();
        assertThat(content.hasRequiredCode()).isFalse();
    }

    @Test
    void newNoteIsReadBackCompletely() {
        GeneratedNoteDto original = TestNotes.fullNote("Two Sum", "Hashing", List.of("arrays"));

        NoteRecordDto dto = noteMapper.toRecordDto(noteWithJson(noteMapper.toJson(original)));

        assertThat(dto.generatedJson()).isEqualTo(original);
    }

    @Test
    void savedCategoryIsUsedBeforeThePattern() {
        Note note = noteWithJson(TestNotes.OLD_NOTE_JSON);
        note.setCategory("Greedy");

        assertThat(noteMapper.toRecordDto(note).category()).isEqualTo("Greedy");
    }

    @Test
    void categoryIsFoundFromThePattern() {
        assertThat(categoryOf("Sliding Window / Two Pointers")).isEqualTo("Sliding Window");
        assertThat(categoryOf("two-pointers")).isEqualTo("Two Pointers");
        assertThat(categoryOf("Binary Search on Answer")).isEqualTo("Binary Search");
        assertThat(categoryOf("Binary Search Tree")).isEqualTo("Tree");
        assertThat(categoryOf("Priority Queue")).isEqualTo("Heap");
        assertThat(categoryOf("1D DP")).isEqualTo("Dynamic Programming");
        assertThat(categoryOf("Prefix Tree (Trie)")).isEqualTo("Trie");
        assertThat(categoryOf("Topological Sort")).isEqualTo("Graph");
        assertThat(categoryOf("HashMap")).isEqualTo("Hashing");
        assertThat(categoryOf("Backtracking")).isEqualTo("Recursion & Backtracking");
    }

    @Test
    void tagsAreUsedIfThePatternSaysNothing() {
        assertThat(categoryOf("Kadane's Algorithm", "arrays", "dynamic-programming")).isEqualTo("Dynamic Programming");
        assertThat(categoryOf(null, "linked_list")).isEqualTo("Linked List");
    }

    @Test
    void categoryIsOthersIfNothingMatches() {
        assertThat(categoryOf("Simulation")).isEqualTo("Others");
        assertThat(categoryOf("Many entries", "misc")).isEqualTo("Others"); // "entries" is not a Trie
        assertThat(categoryOf(null)).isEqualTo("Others");
    }

    @Test
    void brokenJsonShowsAnEmptyNote() {
        NoteRecordDto dto = noteMapper.toRecordDto(noteWithJson("not json"));

        assertThat(dto.generatedJson().title()).isEqualTo("Note");
        assertThat(dto.category()).isEqualTo("Others");
    }

    private String categoryOf(String pattern, String... tags) {
        GeneratedNoteDto oldContent = new GeneratedNoteDto("Title", null, pattern, null, null, null, null, null,
                null, null, null, null, null, null, null, null);
        Note note = noteWithJson(noteMapper.toJson(oldContent));
        note.setTags(noteMapper.toJson(tags));
        return noteMapper.toRecordDto(note).category();
    }

    private Note noteWithJson(String json) {
        Note note = new Note();
        note.setUser(new User());
        note.setGeneratedJson(json);
        return note;
    }
}

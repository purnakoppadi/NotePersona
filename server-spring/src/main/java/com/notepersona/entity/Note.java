package com.notepersona.entity;

import com.notepersona.config.NoteConstants;
import com.notepersona.enums.Platform;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One row of the notes table.
 * The subject is always "DSA" for new notes. Old notes can have another subject.
 */
@Entity
@Table(
    name = "notes",
    indexes = {
        @Index(name = "idx_notes_user_subject", columnList = "user_id, subject"),
        @Index(name = "idx_notes_user_created", columnList = "user_id, created_at")
    }
)
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String subject = NoteConstants.SUBJECT;

    /** Null for old notes that were saved before categories existed. */
    @Column(length = 40)
    private String category;

    @Column(nullable = false, length = 20)
    private String style = "cheat_sheet";

    @Column(name = "coding_language", length = 20)
    private String codingLanguage;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "raw_input", nullable = false, columnDefinition = "TEXT")
    private String rawInput;

    @Column(name = "generated_json", nullable = false, columnDefinition = "TEXT")
    private String generatedJson;

    @Column(name = "tags", nullable = false, columnDefinition = "TEXT")
    private String tags = "[]";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_revised_at")
    private Instant lastRevisedAt;

    // The next four fields are only used by notes that were created from a solved problem
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Platform platform;

    @Column(name = "problem_url", length = 500)
    private String problemUrl;

    @Column(length = 40)
    private String difficulty;

    @Column(name = "solved_at")
    private Instant solvedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (style == null || style.isBlank()) {
            style = "cheat_sheet";
        }
        if (tags == null || tags.isBlank()) {
            tags = "[]";
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getCodingLanguage() {
        return codingLanguage;
    }

    public void setCodingLanguage(String codingLanguage) {
        this.codingLanguage = codingLanguage;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRawInput() {
        return rawInput;
    }

    public void setRawInput(String rawInput) {
        this.rawInput = rawInput;
    }

    public String getGeneratedJson() {
        return generatedJson;
    }

    public void setGeneratedJson(String generatedJson) {
        this.generatedJson = generatedJson;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getLastRevisedAt() {
        return lastRevisedAt;
    }

    public void setLastRevisedAt(Instant lastRevisedAt) {
        this.lastRevisedAt = lastRevisedAt;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public String getProblemUrl() {
        return problemUrl;
    }

    public void setProblemUrl(String problemUrl) {
        this.problemUrl = problemUrl;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Instant getSolvedAt() {
        return solvedAt;
    }

    public void setSolvedAt(Instant solvedAt) {
        this.solvedAt = solvedAt;
    }
}

package com.notepersona.entity;

import com.notepersona.enums.Platform;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

/**
 * One row of the platform_accounts table: a coding profile that a user connected.
 * A user can connect one profile for each platform.
 */
@Entity
@Table(
    name = "platform_accounts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_platform_accounts_user_platform",
            columnNames = {"user_id", "platform"}
        )
    }
)
public class PlatformAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Platform platform;

    @Column(nullable = false, length = 100)
    private String username;

    /** 12:00 AM (Indian time) of the day the user connected. Older problems are never saved. */
    @Column(name = "track_from")
    private Instant trackFrom;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    /** Empty if the last sync worked. */
    @Column(name = "last_error", length = 500)
    private String lastError;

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

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Instant getTrackFrom() {
        return trackFrom;
    }

    public void setTrackFrom(Instant trackFrom) {
        this.trackFrom = trackFrom;
    }

    public Instant getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setLastSyncedAt(Instant lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}

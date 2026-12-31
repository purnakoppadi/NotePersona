package com.notepersona.repository;

import com.notepersona.entity.PlatformAccount;
import com.notepersona.enums.Platform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Reads and saves rows of the platform_accounts table. */
public interface PlatformAccountRepository extends JpaRepository<PlatformAccount, UUID> {

    List<PlatformAccount> findAllByUserId(UUID userId);

    Optional<PlatformAccount> findByIdAndUserId(UUID id, UUID userId);

    Optional<PlatformAccount> findByUserIdAndPlatform(UUID userId, Platform platform);

    /** All users with at least one platform. Only the full sync uses this. */
    @Query("SELECT DISTINCT a.user.id FROM PlatformAccount a")
    List<UUID> findUserIds();
}

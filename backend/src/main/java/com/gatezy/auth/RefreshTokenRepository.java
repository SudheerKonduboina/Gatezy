package com.gatezy.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    Optional<RefreshTokenEntity> findByTokenJti(String tokenJti);

    @Modifying
    @Query("UPDATE RefreshTokenEntity r SET r.revokedAt = :revokedAt WHERE r.tokenJti = :jti AND r.revokedAt IS NULL")
    int revokeByJti(String jti, Instant revokedAt);

    @Modifying
    @Query("UPDATE RefreshTokenEntity r SET r.revokedAt = :revokedAt WHERE r.userId = :userId AND r.revokedAt IS NULL")
    int revokeAllByUserId(UUID userId, Instant revokedAt);
}

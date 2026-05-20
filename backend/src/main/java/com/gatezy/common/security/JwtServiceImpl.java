package com.gatezy.common.security;

import com.gatezy.common.constants.RedisConstants;
import com.gatezy.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class JwtServiceImpl implements JwtService {

    private final SecretKey signingKey;
    private final JwtConfig jwtConfig;
    private final StringRedisTemplate redisTemplate;

    public JwtServiceImpl(JwtConfig jwtConfig, StringRedisTemplate redisTemplate) {
        this.jwtConfig = jwtConfig;
        this.redisTemplate = redisTemplate;

        // Ensure key is at least 256 bits for HS256
        byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            keyBytes = Arrays.copyOf(keyBytes, 32);
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public String generateAccessToken(UserPrincipal principal) {
        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofMinutes(jwtConfig.getAccessTtlMinutes()));

        return Jwts.builder()
                .subject(principal.getId().toString())
                .claim("email", principal.getEmail())
                .claim("role", principal.getRole().name())
                .claim("universityId", principal.getUniversityId().toString())
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    @Override
    public String generateRefreshToken(UserPrincipal principal, String deviceId) {
        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofDays(jwtConfig.getRefreshTtlDays()));
        String jti = UUID.randomUUID().toString();

        String token = Jwts.builder()
                .subject(principal.getId().toString())
                .id(jti)
                .claim("deviceId", deviceId != null ? deviceId : "web")
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();

        // Store in Redis
        long ttlSeconds = Duration.ofDays(jwtConfig.getRefreshTtlDays()).toSeconds();
        storeRefreshToken(jti, principal.getId(), deviceId, ttlSeconds);

        return token;
    }

    @Override
    public Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            log.debug("Token expired: {}", ex.getMessage());
            throw ex;
        } catch (JwtException ex) {
            log.warn("Invalid token: {}", ex.getMessage());
            throw ex;
        }
    }

    @Override
    public UUID getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return UUID.fromString(claims.getSubject());
    }

    @Override
    public String getJtiFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.getId();
    }

    @Override
    public String getRoleFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("role", String.class);
    }

    @Override
    public void storeRefreshToken(String jti, UUID userId, String deviceId, long ttlSeconds) {
        String key = RedisConstants.REFRESH_TOKEN_PREFIX + jti;
        String value = String.format("{\"userId\":\"%s\",\"deviceId\":\"%s\",\"createdAt\":\"%s\"}",
                userId, deviceId != null ? deviceId : "web", Instant.now());
        redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
        log.debug("Stored refresh token jti={} for userId={}", jti, userId);
    }

    @Override
    public void revokeRefreshToken(String jti) {
        String key = RedisConstants.REFRESH_TOKEN_PREFIX + jti;
        Boolean deleted = redisTemplate.delete(key);
        log.info("Revoked refresh token jti={}, found={}", jti, deleted);
    }

    @Override
    public void revokeAllUserRefreshTokens(UUID userId) {
        Set<String> keys = redisTemplate.keys(RedisConstants.REFRESH_TOKEN_PREFIX + "*");
        if (keys != null) {
            int revokedCount = 0;
            for (String key : keys) {
                String value = redisTemplate.opsForValue().get(key);
                if (value != null && value.contains(userId.toString())) {
                    redisTemplate.delete(key);
                    revokedCount++;
                }
            }
            log.info("Revoked {} refresh tokens for userId={}", revokedCount, userId);
        }
    }

    @Override
    public boolean isRefreshTokenValid(String jti) {
        String key = RedisConstants.REFRESH_TOKEN_PREFIX + jti;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}

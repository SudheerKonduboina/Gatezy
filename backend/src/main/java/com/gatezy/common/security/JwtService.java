package com.gatezy.common.security;

import io.jsonwebtoken.Claims;

import java.util.UUID;

public interface JwtService {

    String generateAccessToken(UserPrincipal principal);

    String generateRefreshToken(UserPrincipal principal, String deviceId);

    Claims validateToken(String token);

    UUID getUserIdFromToken(String token);

    String getJtiFromToken(String token);

    String getRoleFromToken(String token);

    void storeRefreshToken(String jti, UUID userId, String deviceId, long ttlSeconds);

    void revokeRefreshToken(String jti);

    void revokeAllUserRefreshTokens(UUID userId);

    boolean isRefreshTokenValid(String jti);
}

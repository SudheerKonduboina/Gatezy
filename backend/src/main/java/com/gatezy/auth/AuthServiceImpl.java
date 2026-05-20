package com.gatezy.auth;

import com.gatezy.auth.dto.*;
import com.gatezy.common.exception.ResourceNotFoundException;
import com.gatezy.common.exception.UnauthorizedException;
import com.gatezy.common.exception.ValidationException;
import com.gatezy.common.logging.LogUtil;
import com.gatezy.common.security.JwtService;
import com.gatezy.common.security.UserPrincipal;
import com.gatezy.config.JwtConfig;
import com.gatezy.university.UniversityEntity;
import com.gatezy.university.UniversityService;
import com.gatezy.users.*;
import com.gatezy.users.dto.UserResponseDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final UniversityService universityService;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        // 1. Normalize email
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        // 2. Check duplicate
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ValidationException("An account with this email already exists");
        }

        // 3. Resolve university
        UUID universityId;
        if (request.getUniversityId() != null) {
            UniversityEntity university = universityService.getUniversityById(request.getUniversityId());
            universityId = university.getId();
        } else {
            UniversityEntity defaultUniversity = universityService.getDefaultUniversity();
            universityId = defaultUniversity.getId();
        }

        // 4. Create user
        UserEntity user = UserEntity.builder()
                .universityId(universityId)
                .name(request.getName().trim())
                .email(normalizedEmail)
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .collegeId(request.getCollegeId().trim())
                .isVerified(false)
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("User registered: email={}, role={}", normalizedEmail, user.getRole());

        // 5. Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        EmailVerificationTokenEntity tokenEntity = EmailVerificationTokenEntity.builder()
                .userId(user.getId())
                .token(verificationToken)
                .expiresAt(Instant.now().plus(Duration.ofHours(24)))
                .build();
        emailVerificationTokenRepository.save(tokenEntity);

        log.info("Email verification token created for userId={}, token={}", user.getId(), verificationToken);

        // 6. For Phase 1: Auto-verify user (no email service yet)
        // In production, send email with verification link instead
        user.setIsVerified(true);
        userRepository.save(user);

        // 7. Generate tokens and return
        UserPrincipal principal = buildPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal, "web");

        // Store refresh token audit record
        storeRefreshTokenAudit(user.getId(), refreshToken, "web", null);

        UserResponseDto userDto = userMapper.toDto(user);

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getAccessTtlMinutes() * 60L)
                .user(userDto)
                .build();
    }

    @Override
    @Transactional
    public AuthResponseDto login(LoginRequestDto request, String ipAddress) {
        // 1. Normalize email
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        // 2. Find user
        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // 3. Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email={}", normalizedEmail);
            throw new UnauthorizedException("Invalid email or password");
        }

        // 4. Check user state
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is deactivated. Contact support.");
        }
        if (!user.getIsVerified()) {
            throw new UnauthorizedException("Please verify your email before logging in.");
        }

        // 5. Generate tokens
        String deviceId = request.getDeviceId() != null ? request.getDeviceId() : "web";
        UserPrincipal principal = buildPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal, deviceId);

        // Store refresh token audit
        storeRefreshTokenAudit(user.getId(), refreshToken, deviceId, ipAddress);

        LogUtil.logAuthEvent(user.getId().toString(), "LOGIN", "Successful login from device=" + deviceId);

        UserResponseDto userDto = userMapper.toDto(user);

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getAccessTtlMinutes() * 60L)
                .user(userDto)
                .build();
    }

    @Override
    @Transactional
    public TokenResponseDto refreshToken(RefreshTokenRequestDto request) {
        try {
            // 1. Validate refresh token
            Claims claims = jwtService.validateToken(request.getRefreshToken());

            // 2. Check it's a refresh token
            String tokenType = claims.get("type", String.class);
            if (!"refresh".equals(tokenType)) {
                throw new UnauthorizedException("Invalid token type");
            }

            // 3. Check jti exists in Redis
            String jti = claims.getId();
            if (!jwtService.isRefreshTokenValid(jti)) {
                throw new UnauthorizedException("Refresh token has been revoked");
            }

            // 4. Revoke old token
            jwtService.revokeRefreshToken(jti);
            refreshTokenRepository.revokeByJti(jti, Instant.now());

            // 5. Load user and generate new tokens
            UUID userId = UUID.fromString(claims.getSubject());
            String deviceId = claims.get("deviceId", String.class);

            UserEntity user = userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("User not found"));

            UserPrincipal principal = buildPrincipal(user);
            String newAccessToken = jwtService.generateAccessToken(principal);
            String newRefreshToken = jwtService.generateRefreshToken(principal, deviceId);

            // Store new refresh token audit
            storeRefreshTokenAudit(userId, newRefreshToken, deviceId, null);

            log.debug("Token refreshed for userId={}", userId);

            return TokenResponseDto.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtConfig.getAccessTtlMinutes() * 60L)
                    .build();

        } catch (JwtException ex) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
    }

    @Override
    @Transactional
    public void logout(LogoutRequestDto request) {
        try {
            Claims claims = jwtService.validateToken(request.getRefreshToken());
            String jti = claims.getId();

            // Revoke in Redis
            jwtService.revokeRefreshToken(jti);

            // Mark revoked in DB
            refreshTokenRepository.revokeByJti(jti, Instant.now());

            UUID userId = UUID.fromString(claims.getSubject());
            LogUtil.logAuthEvent(userId.toString(), "LOGOUT", "User logged out");

        } catch (JwtException ex) {
            // Token already invalid, logout is still successful
            log.debug("Logout with invalid token, ignoring: {}", ex.getMessage());
        }
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationTokenEntity verificationToken = emailVerificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Verification token not found"));

        // Check if already used
        if (verificationToken.getUsedAt() != null) {
            throw new ValidationException("This verification link has already been used");
        }

        // Check if expired
        if (verificationToken.getExpiresAt().isBefore(Instant.now())) {
            throw new ValidationException("This verification link has expired. Please request a new one.");
        }

        // Mark token as used
        verificationToken.setUsedAt(Instant.now());
        emailVerificationTokenRepository.save(verificationToken);

        // Verify user
        UserEntity user = userRepository.findById(verificationToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", verificationToken.getUserId()));
        user.setIsVerified(true);
        userRepository.save(user);

        log.info("Email verified for userId={}", user.getId());
    }

    // ── Private helpers ──────────────────────────────────

    private UserPrincipal buildPrincipal(UserEntity user) {
        return UserPrincipal.builder()
                .id(user.getId())
                .email(user.getEmail())
                .passwordHash(user.getPasswordHash())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .isVerified(user.getIsVerified())
                .universityId(user.getUniversityId())
                .build();
    }

    private void storeRefreshTokenAudit(UUID userId, String refreshToken, String deviceId, String ipAddress) {
        try {
            String jti = jwtService.getJtiFromToken(refreshToken);
            RefreshTokenEntity entity = RefreshTokenEntity.builder()
                    .userId(userId)
                    .tokenJti(jti)
                    .deviceInfo(deviceId)
                    .ipAddress(ipAddress)
                    .expiresAt(Instant.now().plus(Duration.ofDays(jwtConfig.getRefreshTtlDays())))
                    .build();
            refreshTokenRepository.save(entity);
        } catch (Exception ex) {
            log.error("Failed to store refresh token audit: {}", ex.getMessage());
            // Non-critical: don't fail the auth flow
        }
    }
}

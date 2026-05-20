package com.gatezy.auth;

import com.gatezy.auth.dto.*;

public interface AuthService {

    AuthResponseDto register(RegisterRequestDto request);

    AuthResponseDto login(LoginRequestDto request, String ipAddress);

    TokenResponseDto refreshToken(RefreshTokenRequestDto request);

    void logout(LogoutRequestDto request);

    void verifyEmail(String token);
}

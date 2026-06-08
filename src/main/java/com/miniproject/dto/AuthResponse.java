package com.miniproject.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
}

package com.miniproject.service;

import com.miniproject.dto.*;
import com.miniproject.entity.AppUser;
import com.miniproject.entity.Token;
import com.miniproject.enums.TokenType;
import com.miniproject.repository.TokenRepository;
import com.miniproject.repository.UserRepository;
import com.miniproject.security.JwtService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    @Value("${jwt.access-token-expiration-ms}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpiration;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản"));

        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản đã bị khóa");
        }

        revokeAllValidTokens(user);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        saveToken(user, accessToken, TokenType.ACCESS, accessTokenExpiration);
        saveToken(user, refreshToken, TokenType.REFRESH, refreshTokenExpiration);

        log.info("Login thành công cho user={}", user.getUsername());

        return new AuthResponse(accessToken, refreshToken, "Bearer");
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();

        String username = jwtService.extractUsername(refreshToken);
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản"));

        Token tokenInDb = tokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không tồn tại"));

        if (tokenInDb.isExpired() || tokenInDb.isRevoked()) {
            throw new IllegalArgumentException("Refresh Token đã bị thu hồi hoặc hết hạn");
        }

        if (!"REFRESH".equals(jwtService.extractTokenType(refreshToken))) {
            throw new IllegalArgumentException("Token không phải Refresh Token");
        }

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new IllegalArgumentException("Refresh Token không hợp lệ");
        }

        String newAccessToken = jwtService.generateAccessToken(user);
        saveToken(user, newAccessToken, TokenType.ACCESS, accessTokenExpiration);

        log.info("Cấp lại Access Token thành công cho user={}", user.getUsername());

        return new AuthResponse(newAccessToken, refreshToken, "Bearer");
    }

    @Transactional
    public void logout(String accessToken, LogoutRequest request) {
        revokeToken(accessToken);
        revokeToken(request.refreshToken());

        log.info("Logout và revoke token thành công");
    }

    @Transactional
    public void revokeAllValidTokens(AppUser user) {
        tokenRepository.findAllValidTokensByUser(user.getId())
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });
    }

    private void revokeToken(String tokenValue) {
        if (tokenValue == null || tokenValue.isBlank()) {
            return;
        }

        tokenRepository.findByToken(tokenValue)
                .ifPresent(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });
    }

    private void saveToken(
            AppUser user,
            String jwt,
            TokenType type,
            long expirationMs
    ) {
        Token token = Token.builder()
                .token(jwt)
                .tokenType(type)
                .revoked(false)
                .expired(false)
                .expiryDate(LocalDateTime.now().plusNanos(expirationMs * 1_000_000))
                .user(user)
                .build();

        tokenRepository.save(token);
    }
}

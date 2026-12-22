package com.langualaxy.service;

import com.langualaxy.config.JwtProperties;
import com.langualaxy.entity.AppUser;
import com.langualaxy.entity.RefreshToken;
import com.langualaxy.exception.InvalidRefreshTokenException;
import com.langualaxy.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final JwtProperties jwtProperties;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public String create(AppUser user) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(refreshToken, user,
                Instant.now().plus(jwtProperties.refreshExpiration())));
        return refreshToken;
    }

    @Transactional
    public AppUser rotate(String refreshToken) {
        RefreshToken dbRefreshToken = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid or expired refresh token"));
        if (dbRefreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Invalid or expired refresh token");
        }
        refreshTokenRepository.delete(dbRefreshToken);
        return dbRefreshToken.getUser();
    }

    @Transactional
    public void delete(String refreshToken) {
        refreshTokenRepository.deleteByToken(refreshToken);
    }
}

package com.langualaxy.service;

import com.langualaxy.config.JwtProperties;
import com.langualaxy.entity.AppUser;
import com.langualaxy.entity.RefreshToken;
import com.langualaxy.exception.InvalidRefreshTokenException;
import com.langualaxy.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    RefreshTokenRepository refreshTokenRepository;

    RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, new
                JwtProperties(null, Duration.ofHours(1)
                , Duration.ofDays(7)));
    }

    @Test
    void expiredTokenThrows() {
        String refresh = "refresh";
        when(refreshTokenRepository.findByToken("refresh")).thenReturn(Optional.of(new RefreshToken(refresh,
                new AppUser(), Instant.now().minus(Duration.ofHours(5L)))));
        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(refresh));

    }

    @Test
    void unknownTokenThrows() {
        String refresh = "refresh";
        when(refreshTokenRepository.findByToken("refresh")).thenReturn(Optional.empty());
        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate(refresh));
    }

    @Test
    void validTokenIsDeletedAndUserReturned() {
        String refresh = "refresh";
        AppUser requestUser = new AppUser("user", "email", "password");
        RefreshToken token = new RefreshToken(refresh, requestUser, Instant.now().plus(Duration.ofHours(5L)));
        when(refreshTokenRepository.findByToken(refresh)).thenReturn(Optional.of(token));
        AppUser user = refreshTokenService.rotate(refresh);
        assertEquals(requestUser, user);
        verify(refreshTokenRepository).delete(token);

    }
}

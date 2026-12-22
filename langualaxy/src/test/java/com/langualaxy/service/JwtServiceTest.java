package com.langualaxy.service;

import com.langualaxy.config.JwtProperties;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtServiceTest {
    JwtService jwtService = new JwtService(new
            JwtProperties("oRAJCZMCLoZKrB3CrIHPNpa5TsRxwsmE8jE7HknPOSk=", Duration.ofHours(1)
            , Duration.ofDays(7)));

    @Test
    void jwtCorrect() {
        String jws = jwtService.generateToken("Test");
        String username = jwtService.readJwt(jws);
        assertEquals("Test", username);
    }

    @Test
    void jwtIncorrectSignature() {
        JwtService jwtService2 = new JwtService(
                new JwtProperties("cynVjp1rYX+hBqBSy+BsLzr4w2vgdL776BDaz/mnEuo=", Duration.ofHours(1),
                        Duration.ofDays(7)));
        String jws = jwtService2.generateToken("Test");
        assertThrows(SignatureException.class, () -> jwtService.readJwt(jws));
    }

    @Test
    void jwtExpired() {
        JwtService jwtService2 = new JwtService(
                new JwtProperties("oRAJCZMCLoZKrB3CrIHPNpa5TsRxwsmE8jE7HknPOSk=", Duration.ofMinutes(-1),
                        Duration.ofDays(7)));
        String jws = jwtService2.generateToken("Test");
        assertThrows(ExpiredJwtException.class, () -> jwtService.readJwt(jws));
    }
}

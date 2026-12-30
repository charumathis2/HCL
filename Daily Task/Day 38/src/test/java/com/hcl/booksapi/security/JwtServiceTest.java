package com.hcl.booksapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Duration;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    private final UserDetails sampleUser = User.builder()
            .username("alice")
            .password("encoded")
            .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
            .build();

    @Test
    void accessTokenHasThreePartsAndExpiresInFiveMinutes() {
        JwtService jwtService = new JwtService(TEST_SECRET, 300_000L, 604_800_000L);

        String token = jwtService.generateAccessToken(sampleUser);
        assertEquals(3, token.split("\\.").length);

        Claims claims = jwtService.parseAndValidate(token, JwtService.TYPE_ACCESS);
        assertEquals("alice", claims.getSubject());
        assertNotNull(claims.getId());
        long ttlSeconds = Duration.between(
                claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant()).getSeconds();
        assertEquals(300L, ttlSeconds);
    }

    @Test
    void rejectsTamperedTokenSignature() {
        JwtService jwtService = new JwtService(TEST_SECRET, 300_000L, 604_800_000L);
        String token = jwtService.generateAccessToken(sampleUser);
        String[] parts = token.split("\\.");
        // Tamper the payload segment while keeping the original signature
        String tamperedPayload = parts[1].substring(0, parts[1].length() - 2) + "AA";
        String tampered = parts[0] + "." + tamperedPayload + "." + parts[2];

        assertThrows(JwtException.class,
                () -> jwtService.parseAndValidate(tampered, JwtService.TYPE_ACCESS));
    }

    @Test
    void rejectsExpiredAccessToken() throws InterruptedException {
        JwtService shortLived = new JwtService(TEST_SECRET, 10L, 60_000L);
        String token = shortLived.generateAccessToken(sampleUser);
        Thread.sleep(50L);

        assertThrows(ExpiredJwtException.class,
                () -> shortLived.parseAndValidate(token, JwtService.TYPE_ACCESS));
    }

    @Test
    void rejectsRefreshTokenUsedAsAccessToken() {
        JwtService jwtService = new JwtService(TEST_SECRET, 300_000L, 604_800_000L);
        String refreshToken = jwtService.generateRefreshToken(sampleUser);

        assertThrows(JwtException.class,
                () -> jwtService.parseAndValidate(refreshToken, JwtService.TYPE_ACCESS));
    }
}

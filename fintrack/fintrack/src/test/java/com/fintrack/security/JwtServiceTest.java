package com.fintrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "my-secret-key-that-is-at-least-256-bits-long!!!";
    private static final long ACCESS_EXPIRATION = 900000L; // 15 minutes
    private static final long REFRESH_EXPIRATION = 604800000L; // 7 days

    private JwtService jwtService;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        secretKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        jwtService = new JwtService(SECRET, ACCESS_EXPIRATION, REFRESH_EXPIRATION);
    }

    @Test
    void generateAccessToken_shouldCreateValidToken() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();

        String token = jwtService.generateAccessToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("john@test.com", claims.getSubject());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void generateRefreshToken_shouldCreateValidToken() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();

        String token = jwtService.generateRefreshToken(userDetails);

        assertNotNull(token);

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("john@test.com", claims.getSubject());
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void extractEmail_shouldReturnSubjectFromToken() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        String email = jwtService.extractEmail(token);

        assertEquals("john@test.com", email);
    }

    @Test
    void extractExpiration_shouldReturnExpirationDate() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        Date expiration = jwtService.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, userDetails);

        assertTrue(valid);
    }

    @Test
    void isTokenValid_shouldReturnFalseForWrongUser() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();
        UserDetails otherUser = User.withUsername("jane@test.com")
                .password("password")
                .roles("USER")
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        boolean valid = jwtService.isTokenValid(token, otherUser);

        assertFalse(valid);
    }

    @Test
    void isTokenValid_shouldReturnFalseForInvalidToken() {
        UserDetails userDetails = User.withUsername("john@test.com")
                .password("password")
                .roles("USER")
                .build();

        boolean valid = jwtService.isTokenValid("invalid.token.string", userDetails);

        assertFalse(valid);
    }
}

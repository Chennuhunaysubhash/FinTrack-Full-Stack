package com.fintrack.auth;

import com.fintrack.auth.dto.AuthResponse;
import com.fintrack.auth.dto.LoginRequest;
import com.fintrack.auth.dto.RegisterRequest;
import com.fintrack.auth.dto.RefreshTokenRequest;
import com.fintrack.auth.document.RefreshToken;
import com.fintrack.auth.repository.RefreshTokenRepository;
import com.fintrack.security.JwtService;
import com.fintrack.security.SecurityUser;
import com.fintrack.user.document.User;
import com.fintrack.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private RefreshTokenService refreshTokenService;
    private JwtService jwtService;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        refreshTokenService = mock(RefreshTokenService.class);
        jwtService = mock(JwtService.class);
        authenticationManager = mock(AuthenticationManager.class);
        passwordEncoder = mock(PasswordEncoder.class);

        authService = new AuthService(
                userRepository, refreshTokenRepository, refreshTokenService,
                jwtService, authenticationManager, passwordEncoder
        );
    }

    @Test
    void register_shouldCreateUserAndReturnTokens() {
        RegisterRequest request = new RegisterRequest("John", "john@test.com", "password123");
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(jwtService.generateAccessToken(any())).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(any())).thenReturn("refreshToken");

        User savedUser = new User("John", "john@test.com", "encodedPassword", List.of("USER"), "ACTIVE");
        savedUser.setId("user1");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(refreshTokenService.createRefreshToken(any(User.class), anyString())).thenReturn(
                new RefreshToken("user1", "refreshToken", Instant.now().plusSeconds(7 * 24 * 60 * 60))
        );

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("accessToken", response.accessToken());
        assertEquals("refreshToken", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("John", "john@test.com", "password123");
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_shouldAuthenticateAndReturnTokens() {
        LoginRequest request = new LoginRequest("john@test.com", "password123");
        User user = new User("John", "john@test.com", "encodedPassword", List.of("USER"), "ACTIVE");
        savedUserId(user, "user1");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(any())).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(any())).thenReturn("refreshToken");
        when(refreshTokenService.createRefreshToken(any(User.class), anyString())).thenReturn(
                new RefreshToken("user1", "refreshToken", Instant.now().plusSeconds(7 * 24 * 60 * 60))
        );

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("accessToken", response.accessToken());
        assertEquals("refreshToken", response.refreshToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_shouldThrowWhenUserNotFound() {
        LoginRequest request = new LoginRequest("john@test.com", "wrongPassword");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));
    }

    @Test
    void refresh_shouldRotateTokens() {
        String oldRefreshToken = "oldRefreshToken";
        RefreshTokenRequest request = new RefreshTokenRequest(oldRefreshToken);
        RefreshToken storedToken = new RefreshToken("user1", oldRefreshToken, Instant.now().plusSeconds(7 * 24 * 60 * 60));
        User user = new User("John", "john@test.com", "encodedPassword", List.of("USER"), "ACTIVE");
        savedUserId(user, "user1");

        when(jwtService.extractEmail(oldRefreshToken)).thenReturn("john@test.com");
        when(refreshTokenRepository.findByToken(oldRefreshToken)).thenReturn(Optional.of(storedToken));
        when(userRepository.findById("user1")).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(any())).thenReturn("newAccessToken");
        when(jwtService.generateRefreshToken(any())).thenReturn("newRefreshToken");

        AuthResponse response = authService.refresh(request);

        assertNotNull(response);
        assertEquals("newAccessToken", response.accessToken());
        assertEquals("newRefreshToken", response.refreshToken());
        verify(refreshTokenService).revokeRefreshToken(oldRefreshToken);
    }

    @Test
    void refresh_shouldThrowWhenTokenExpired() {
        RefreshTokenRequest request = new RefreshTokenRequest("expiredToken");
        RefreshToken expiredToken = new RefreshToken("user1", "expiredToken", Instant.now().minusSeconds(1));

        when(jwtService.extractEmail("expiredToken")).thenReturn("john@test.com");
        when(refreshTokenRepository.findByToken("expiredToken")).thenReturn(Optional.of(expiredToken));
        when(refreshTokenService.verifyExpiration(expiredToken)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.refresh(request));
        verify(refreshTokenService).revokeRefreshToken("expiredToken");
    }

    @Test
    void logout_shouldRevokeToken() {
        authService.logout("someToken");
        verify(refreshTokenService).revokeRefreshToken("someToken");
    }

    private void savedUserId(User user, String id) {
        user.setId(id);
    }
}

package com.fintrack.auth;

import com.fintrack.auth.dto.AuthResponse;
import com.fintrack.auth.dto.LoginRequest;
import com.fintrack.auth.dto.RegisterRequest;
import com.fintrack.auth.dto.RefreshTokenRequest;
import com.fintrack.auth.document.RefreshToken;
import com.fintrack.auth.repository.RefreshTokenRepository;
import com.fintrack.user.document.User;
import com.fintrack.user.repository.UserRepository;
import com.fintrack.security.JwtService;
import com.fintrack.security.SecurityUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       RefreshTokenService refreshTokenService,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered: " + request.email());
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                List.of("USER"),
                "ACTIVE"
        );
        userRepository.save(user);

        SecurityUser securityUser = new SecurityUser(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRoles(),
                "ACTIVE".equals(user.getStatus())
        );

        String accessToken = jwtService.generateAccessToken(securityUser);
        String refreshToken = jwtService.generateRefreshToken(securityUser);
        refreshTokenService.createRefreshToken(user, refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.email()));

        SecurityUser securityUser = new SecurityUser(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRoles(),
                "ACTIVE".equals(user.getStatus())
        );

        String accessToken = jwtService.generateAccessToken(securityUser);
        String refreshToken = jwtService.generateRefreshToken(securityUser);
        refreshTokenService.createRefreshToken(user, refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();

        String email = jwtService.extractEmail(refreshToken);
        if (email == null) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (refreshTokenService.verifyExpiration(storedToken)) {
            refreshTokenService.revokeRefreshToken(refreshToken);
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }

        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getEmail().equals(email)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        refreshTokenService.revokeRefreshToken(refreshToken);

        SecurityUser securityUser = new SecurityUser(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRoles(),
                "ACTIVE".equals(user.getStatus())
        );

        String newAccessToken = jwtService.generateAccessToken(securityUser);
        String newRefreshToken = jwtService.generateRefreshToken(securityUser);
        refreshTokenService.createRefreshToken(user, newRefreshToken);

        return new AuthResponse(newAccessToken, newRefreshToken);
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
    }
}

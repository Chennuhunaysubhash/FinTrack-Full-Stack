package com.fintrack.auth;

import com.fintrack.auth.document.RefreshToken;
import com.fintrack.auth.repository.RefreshTokenRepository;
import com.fintrack.user.document.User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefreshToken(User user, String token) {
        Instant expiryDate = Instant.now().plusSeconds(7 * 24 * 60 * 60); // 7 days

        RefreshToken refreshToken = new RefreshToken(user.getId(), token, expiryDate);
        return refreshTokenRepository.save(refreshToken);
    }

    public boolean verifyExpiration(RefreshToken token) {
        return token.getExpiryDate().compareTo(Instant.now()) < 0 || token.isRevoked();
    }

    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    public void revokeAllByUserId(String userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }
}

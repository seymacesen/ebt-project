package com.ebt.ebt_backendd.infrastructure.service;

import com.ebt.ebt_backendd.domain.exception.AuthenticationException;
import com.ebt.ebt_backendd.domain.model.RefreshToken;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.infrastructure.repository.RefreshTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {
    
    private final RefreshTokenJpaRepository refreshTokenRepository;
    
    @Value("${jwt.refresh-token-expiration}")
    private Long refreshTokenExpiration;
    
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration))
                .isRevoked(false)
                .build();
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> AuthenticationException.invalidToken());
    }
    
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw AuthenticationException.invalidToken();
        }
        
        if (token.getIsRevoked()) {
            throw AuthenticationException.invalidToken();
        }
        
        return token;
    }
    
    public void revokeRefreshToken(String token) {
        RefreshToken refreshToken = findByToken(token);
        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);
        log.info("Refresh token revoked: {}", token);
    }
    
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.revokeAllUserTokens(userId, LocalDateTime.now());
        log.info("All refresh tokens revoked for user: {}", userId);
    }
    
    @Scheduled(fixedRate = 86400000) // Run daily
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        List<RefreshToken> expiredTokens = refreshTokenRepository.findExpiredTokens(now);
        
        if (!expiredTokens.isEmpty()) {
            refreshTokenRepository.deleteExpiredTokens(now);
            log.info("Cleaned up {} expired refresh tokens", expiredTokens.size());
        }
    }
}

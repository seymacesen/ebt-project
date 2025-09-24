package com.ebt.ebt_backendd.infrastructure.util;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void testGenerateAndValidateToken() {
        // Given
        String username = "testuser";
        Long userId = 1L;
        String email = "test@example.com";

        // When
        String token = jwtService.generateAccessToken(username, userId, email);

        // Then
        assertNotNull(token);
        assertTrue(jwtService.validateToken(token));
        assertEquals(username, jwtService.extractUsername(token));
        assertEquals(userId, jwtService.extractUserId(token));
        assertEquals(email, jwtService.extractEmail(token));
    }

    @Test
    void testTokenExpiration() {
        // Given
        String username = "testuser";
        Long userId = 1L;
        String email = "test@example.com";

        // When
        String token = jwtService.generateAccessToken(username, userId, email);

        // Then
        assertFalse(jwtService.isTokenExpired(token));
        assertNotNull(jwtService.getTokenExpirationTime(token));
        assertNotNull(jwtService.getTokenIssuedTime(token));
    }
}


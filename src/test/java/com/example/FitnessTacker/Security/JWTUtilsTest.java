package com.example.FitnessTacker.Security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JWTUtilsTest {
    private final String validSecret = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    @Test
    void generatedTokenCanBeValidatedAndParsed() {
        JWTUtils jwtUtils = new JWTUtils(validSecret, 60000);
        String token = jwtUtils.generateToken("user-1", "USER");

        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals("user-1", jwtUtils.getUserIdFromToken(token));
        assertEquals("USER", jwtUtils.getAllClaims(token).get("roles", java.util.List.class).get(0));
    }

    @Test
    void rejectsMissingSecret() {
        assertThrows(IllegalStateException.class, () -> new JWTUtils(" ", 60000));
    }

    @Test
    void rejectsSecretShorterThan256Bits() {
        String shortSecret = Base64.getEncoder().encodeToString("short".getBytes());
        assertThrows(IllegalStateException.class, () -> new JWTUtils(shortSecret, 60000));
    }

    @Test
    void rejectsNonPositiveTokenLifetime() {
        assertThrows(IllegalStateException.class, () -> new JWTUtils(validSecret, 0));
    }
}

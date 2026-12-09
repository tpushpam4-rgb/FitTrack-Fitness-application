package com.example.FitnessTacker.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Component
public class JWTUtils {
    private final SecretKey signingKey;
    private final long jwtExpirationMs;

    public JWTUtils(
            @Value("${fittrack.jwt.secret-base64}") String jwtSecretBase64,
            @Value("${fittrack.jwt.expiration-ms:172800000}") long jwtExpirationMs) {
        if (jwtSecretBase64 == null || jwtSecretBase64.isBlank()) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must be configured.");
        }
        byte[] decoded;
        try {
            decoded = Decoders.BASE64.decode(jwtSecretBase64);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must be valid Base64.", ex);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must decode to at least 32 random bytes.");
        }
        if (jwtExpirationMs <= 0) {
            throw new IllegalStateException("JWT_EXPIRATION_MS must be greater than zero.");
        }
        this.signingKey = Keys.hmacShaKeyFor(decoded);
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        return bearerToken != null && bearerToken.startsWith("Bearer ")
                ? bearerToken.substring(7) : null;
    }

    public String generateToken(String userId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userId)
                .claim("roles", List.of(role))
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpirationMs))
                .signWith(signingKey)
                .compact();
    }

    public boolean validateJwtToken(String token) {
        try {
            Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public String getUserIdFromToken(String jwt) {
        return Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(jwt).getPayload().getSubject();
    }

    public Claims getAllClaims(String jwt) {
        return Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(jwt).getPayload();
    }
}

package com.example.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtService {

    /** Demo secret — replace with a secure key or external config in production (min 256 bits for HS256). */
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(
            "change-me-to-a-32-byte-secret-key!!".getBytes(StandardCharsets.UTF_8));

    private static final long EXPIRATION_MS = 12 * 60 * 60 * 1000L;

    public String generateToken(UserDetails user) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(EXPIRATION_MS);
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(SIGNING_KEY)
                .compact();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isValid(String token, UserDetails user) {
        try {
            Claims claims = parseClaims(token);
            return claims.getSubject().equals(user.getUsername())
                    && !claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(SIGNING_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}

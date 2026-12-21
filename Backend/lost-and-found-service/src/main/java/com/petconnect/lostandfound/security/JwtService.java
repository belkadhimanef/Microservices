package com.petconnect.lostandfound.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;

/**
 * Verifies and reads JWTs produced by the User Service.
 *
 * <p>This service only <em>validates</em> and <em>reads</em> tokens; it never
 * generates them.  The token format mirrors the User Service exactly:
 * <ul>
 *   <li>{@code sub}    – user email</li>
 *   <li>{@code userId} – Long user ID</li>
 *   <li>{@code role}   – e.g. "USER" or "ADMIN"</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        Object raw = parseClaims(token).get("userId");
        if (raw instanceof Integer i) return i.longValue();
        if (raw instanceof Long l)    return l;
        return Long.parseLong(raw.toString());
    }

    public String extractRole(String token) {
        return (String) parseClaims(token).get("role");
    }

    // ── Internal ──────────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key signingKey() {
        byte[] keyBytes = jwtProperties.getSecret()
                .getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

package com.f9solutions.auth.security;

import com.f9solutions.auth.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ── Token generation ─────────────────────────────────────────────────────

    /**
     * Creates a signed JWT access-token for the given user.
     * Claims included: sub (email), userId, roles, iat, exp.
     */
    public String generateAccessToken(User user) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("userId", String.valueOf(user.getId()))
                .claim("roles",  user.getRole().name())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(signingKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Generates a cryptographically random, opaque refresh-token string.
     * The token itself is stored in the database; it carries no embedded claims.
     */
    public String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }

    // ── Token validation ─────────────────────────────────────────────────────

    /**
     * Returns {@code true} when the token is structurally valid, signed with
     * the configured secret, and has not expired.
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT token is malformed: {}", e.getMessage());
        } catch (SignatureException e) {
            log.warn("JWT signature validation failed: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    // ── Claims extraction ─────────────────────────────────────────────────────

    /**
     * Returns the email address (subject claim) embedded in the token.
     * Throws if the token is invalid or expired.
     */
    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Returns the userId claim embedded in the token as a {@code Long}.
     */
    public Long getUserIdFromToken(String token) {
        String userId = parseClaims(token).get("userId", String.class);
        return userId != null ? Long.parseLong(userId) : null;
    }

    /**
     * Returns the roles claim embedded in the token (a comma-separated string
     * when a user holds multiple roles, or a single role name).
     */
    public String getRolesFromToken(String token) {
        return parseClaims(token).get("roles", String.class);
    }

    /**
     * Returns the expiration {@link Date} of the token.
     */
    public Date getExpirationFromToken(String token) {
        return parseClaims(token).getExpiration();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key signingKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}

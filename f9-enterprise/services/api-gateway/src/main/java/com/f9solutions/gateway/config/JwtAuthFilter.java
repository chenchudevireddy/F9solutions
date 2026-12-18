package com.f9solutions.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Routes that do not require a valid JWT. Requests matching any of these
     * patterns pass straight through to the downstream service.
     */
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/**",
            "/api/public/**",
            "/actuator/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Skip JWT validation for public routes
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        // Extract the Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header for path: {}", path);
            return unauthorized(exchange);
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = parseToken(token);

            String userId  = claims.get("userId",  String.class);
            String email   = claims.getSubject();
            String roles   = claims.get("roles",   String.class);

            // Forward user identity to downstream services via request headers
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id",    userId  != null ? userId  : "")
                    .header("X-User-Email", email   != null ? email   : "")
                    .header("X-User-Roles", roles   != null ? roles   : "")
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (ExpiredJwtException e) {
            log.warn("Expired JWT token for path {}: {}", path, e.getMessage());
            return unauthorized(exchange);
        } catch (UnsupportedJwtException | MalformedJwtException | SignatureException e) {
            log.warn("Invalid JWT token for path {}: {}", path, e.getMessage());
            return unauthorized(exchange);
        } catch (Exception e) {
            log.error("Unexpected error validating JWT for path {}: {}", path, e.getMessage());
            return unauthorized(exchange);
        }
    }

    // Run before most other filters so downstream filters see the enriched headers
    @Override
    public int getOrder() {
        return -100;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private Claims parseToken(String token) {
        Key signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        byte[] body = "{\"success\":false,\"message\":\"Unauthorized: invalid or missing token\"}".getBytes(StandardCharsets.UTF_8);
        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body))
        );
    }
}

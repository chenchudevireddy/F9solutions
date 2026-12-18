package com.f9solutions.auth.controller;

import com.f9solutions.auth.dto.*;
import com.f9solutions.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing all authentication and user-identity endpoints.
 *
 * <p>All routes are prefixed with {@code /api/auth}.</p>
 *
 * <p>Protected endpoints rely on the {@code X-User-Id} header injected by the
 * API Gateway after successful JWT validation rather than on a local security
 * filter, keeping this service stateless.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ── Registration ──────────────────────────────────────────────────────────

    /**
     * {@code POST /api/auth/register}
     *
     * <p>Creates a new local user account. Returns {@code 201 Created} on
     * success.</p>
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        log.info("Registration attempt for email={}", request.getEmail());
        AuthResponse authResponse = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(authResponse, "User registered successfully"));
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * {@code POST /api/auth/login}
     *
     * <p>Authenticates a local user and returns access + refresh tokens.</p>
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        log.info("Login attempt for email={}", request.getEmail());
        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Login successful"));
    }

    // ── Token refresh ─────────────────────────────────────────────────────────

    /**
     * {@code POST /api/auth/refresh}
     *
     * <p>Exchanges a valid refresh token for a new access token.</p>
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse authResponse = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Token refreshed successfully"));
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    /**
     * {@code POST /api/auth/logout}
     *
     * <p>Revokes the supplied refresh token. Requires the user to be
     * authenticated (gateway injects {@code X-User-Id}).</p>
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    // ── Current user ──────────────────────────────────────────────────────────

    /**
     * {@code GET /api/auth/me}
     *
     * <p>Returns the profile of the currently authenticated user. The user
     * identity is taken from the {@code X-User-Id} header set by the API
     * Gateway.</p>
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(
            @RequestHeader("X-User-Id") String userId) {

        UserDto userDto = authService.getUserById(Long.parseLong(userId));
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }

    // ── OAuth2 authorize redirect ─────────────────────────────────────────────

    /**
     * {@code GET /api/auth/oauth2/authorize/{provider}}
     *
     * <p>Returns the OAuth2 authorization URL for the given provider so the
     * Angular SPA can redirect the user. Spring Security handles the actual
     * flow at {@code /oauth2/authorization/{provider}}; this endpoint simply
     * tells the client where to redirect.</p>
     */
    @GetMapping("/oauth2/authorize/{provider}")
    public ResponseEntity<ApiResponse<String>> getOAuth2AuthorizationUrl(
            @PathVariable String provider) {

        // The standard Spring Security OAuth2 authorization endpoint
        String authorizationUrl = "/oauth2/authorization/" + provider.toLowerCase();
        return ResponseEntity.ok(
                ApiResponse.success(authorizationUrl, "OAuth2 authorization URL for " + provider));
    }

    // ── Exception handlers ────────────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFound(
            jakarta.persistence.EntityNotFoundException ex) {
        log.warn("Entity not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(
            org.springframework.security.core.AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid email or password"));
    }
}

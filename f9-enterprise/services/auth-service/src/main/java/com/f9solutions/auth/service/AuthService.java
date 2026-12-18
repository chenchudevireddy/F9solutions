package com.f9solutions.auth.service;

import com.f9solutions.auth.dto.*;
import com.f9solutions.auth.model.RefreshToken;
import com.f9solutions.auth.model.User;
import com.f9solutions.auth.model.User.Provider;
import com.f9solutions.auth.model.User.Role;
import com.f9solutions.auth.repository.RefreshTokenRepository;
import com.f9solutions.auth.repository.UserRepository;
import com.f9solutions.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository         userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider       jwtTokenProvider;
    private final PasswordEncoder        passwordEncoder;
    private final AuthenticationManager  authenticationManager;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    // ── Registration ──────────────────────────────────────────────────────────

    /**
     * Registers a new local user, hashes their password, persists the record,
     * and returns a fully populated {@link AuthResponse}.
     *
     * @throws IllegalArgumentException when the e-mail is already in use
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(Role.USER)
                .provider(Provider.LOCAL)
                .emailVerified(false)
                .active(true)
                .build();

        userRepository.save(user);
        log.info("Registered new user: email={}", user.getEmail());

        return buildAuthResponse(user);
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Authenticates a local user via e-mail and password.
     * Sets the authenticated principal in the {@link SecurityContextHolder}.
     *
     * @throws org.springframework.security.core.AuthenticationException on bad credentials
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found after successful authentication"));

        // Invalidate all existing refresh tokens (single active session)
        refreshTokenRepository.deleteByUser(user);

        log.info("User logged in: email={}", user.getEmail());
        return buildAuthResponse(user);
    }

    // ── Token refresh ─────────────────────────────────────────────────────────

    /**
     * Exchanges a valid, non-expired refresh token for a new access token.
     * The refresh token itself is NOT rotated – call logout to revoke it.
     *
     * @param rawRefreshToken the opaque refresh token string sent by the client
     * @throws IllegalArgumentException when the token is unknown or expired
     */
    @Transactional
    public AuthResponse refreshToken(String rawRefreshToken) {
        RefreshToken stored = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (stored.isExpired()) {
            refreshTokenRepository.delete(stored);
            throw new IllegalArgumentException("Refresh token has expired. Please log in again.");
        }

        User user       = stored.getUser();
        String newAccess = jwtTokenProvider.generateAccessToken(user);

        return AuthResponse.builder()
                .accessToken(newAccess)
                .refreshToken(rawRefreshToken)   // same refresh token
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(toUserDto(user))
                .build();
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    /**
     * Revokes the supplied refresh token, effectively terminating the session.
     * This method is idempotent – deleting a token that does not exist is safe.
     *
     * @param rawRefreshToken the opaque refresh token to revoke
     */
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByToken(rawRefreshToken)
                .ifPresent(token -> {
                    refreshTokenRepository.delete(token);
                    log.info("Logged out user: email={}", token.getUser().getEmail());
                });
    }

    // ── User retrieval ────────────────────────────────────────────────────────

    /**
     * Returns a {@link UserDto} for the given user ID.
     *
     * @throws jakarta.persistence.EntityNotFoundException when the user does not exist
     */
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("User not found: " + id));
        return toUserDto(user);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user) {
        String accessToken  = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken();

        RefreshToken storedToken = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .build();
        refreshTokenRepository.save(storedToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(toUserDto(user))
                .build();
    }

    public static UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .provider(user.getProvider())
                .avatarUrl(user.getAvatarUrl())
                .emailVerified(user.isEmailVerified())
                .build();
    }
}

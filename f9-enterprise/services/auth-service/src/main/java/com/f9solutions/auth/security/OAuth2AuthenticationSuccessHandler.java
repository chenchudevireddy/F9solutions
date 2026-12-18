package com.f9solutions.auth.security;

import com.f9solutions.auth.model.RefreshToken;
import com.f9solutions.auth.model.User;
import com.f9solutions.auth.repository.RefreshTokenRepository;
import com.f9solutions.auth.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Instant;

/**
 * Invoked by Spring Security after a successful OAuth2 login.
 *
 * <p>Generates a JWT access-token and a refresh-token for the authenticated
 * user, then redirects the browser to the Angular callback route carrying both
 * tokens as query parameters.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider     jwtTokenProvider;
    private final UserRepository       userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        User user = userRepository.findByEmail(oAuth2User.getEmail())
                .orElseThrow(() -> new IllegalStateException(
                        "OAuth2 user not found in DB after successful login: " + oAuth2User.getEmail()));

        // Invalidate any existing refresh tokens for this user (single-session policy)
        refreshTokenRepository.deleteByUser(user);

        String accessToken  = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken();

        RefreshToken storedToken = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .build();
        refreshTokenRepository.save(storedToken);

        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendUrl + "/auth/callback")
                .queryParam("token",        accessToken)
                .queryParam("refreshToken", refreshToken)
                .build()
                .toUriString();

        log.info("OAuth2 login successful for user={}, redirecting to frontend callback", user.getEmail());
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}

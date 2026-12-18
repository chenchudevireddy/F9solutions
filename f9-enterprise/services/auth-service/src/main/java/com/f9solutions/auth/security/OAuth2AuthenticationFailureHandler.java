package com.f9solutions.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Invoked by Spring Security when an OAuth2 login attempt fails (e.g. user
 * denied access, provider returned an error, or our service raised an
 * exception during user processing).
 *
 * <p>Redirects the browser back to the Angular login page with an
 * {@code error} query parameter so the UI can display an appropriate
 * message.</p>
 */
@Slf4j
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        log.warn("OAuth2 authentication failed: {}", exception.getMessage());

        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendUrl + "/auth/login")
                .queryParam("error", "oauth2_error")
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}

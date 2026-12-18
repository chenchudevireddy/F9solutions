package com.f9solutions.auth.security;

import com.f9solutions.auth.model.User;
import com.f9solutions.auth.model.User.Provider;
import com.f9solutions.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Custom {@link DefaultOAuth2UserService} that persists / updates the
 * authenticated OAuth2 user in the local database and returns a
 * {@link CustomOAuth2User} principal.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        try {
            return processOAuth2User(userRequest, oAuth2User);
        } catch (OAuth2AuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            // Wrap any unexpected exception so Spring Security handles it uniformly
            throw new InternalAuthenticationServiceException(ex.getMessage(), ex);
        }
    }

    // ── Internal processing ───────────────────────────────────────────────────

    private CustomOAuth2User processOAuth2User(OAuth2UserRequest request, OAuth2User oAuth2User) {
        String registrationId = request.getClientRegistration().getRegistrationId();
        Provider provider     = resolveProvider(registrationId);
        OAuth2UserInfo info   = buildUserInfo(provider, oAuth2User.getAttributes());

        if (!StringUtils.hasText(info.getEmail())) {
            throw new OAuth2AuthenticationException(
                    "Email not provided by OAuth2 provider. " +
                    "Please ensure your account has a public email address.");
        }

        User user = userRepository
                .findByProviderAndProviderId(provider, info.getId())
                .map(existing -> updateExistingUser(existing, info))
                .orElseGet(() -> registerNewUser(provider, info));

        log.debug("OAuth2 login: provider={}, email={}, userId={}", provider, user.getEmail(), user.getId());
        return new CustomOAuth2User(user, oAuth2User.getAttributes());
    }

    private User registerNewUser(Provider provider, OAuth2UserInfo info) {
        // Split the display name into first / last
        String[] nameParts = splitName(info.getName());

        User user = User.builder()
                .email(info.getEmail())
                .firstName(nameParts[0])
                .lastName(nameParts[1])
                .provider(provider)
                .providerId(info.getId())
                .avatarUrl(info.getImageUrl())
                .emailVerified(true)   // OAuth2 providers have already verified the email
                .active(true)
                .role(User.Role.USER)
                .build();

        return userRepository.save(user);
    }

    private User updateExistingUser(User existing, OAuth2UserInfo info) {
        String[] nameParts = splitName(info.getName());
        existing.setFirstName(nameParts[0]);
        existing.setLastName(nameParts[1]);
        existing.setAvatarUrl(info.getImageUrl());
        return userRepository.save(existing);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Provider resolveProvider(String registrationId) {
        return switch (registrationId.toLowerCase()) {
            case "google" -> Provider.GOOGLE;
            case "github" -> Provider.GITHUB;
            default -> throw new OAuth2AuthenticationException(
                    "Unsupported OAuth2 provider: " + registrationId);
        };
    }

    private OAuth2UserInfo buildUserInfo(Provider provider, java.util.Map<String, Object> attributes) {
        return switch (provider) {
            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            case GITHUB -> new GithubOAuth2UserInfo(attributes);
            default     -> throw new OAuth2AuthenticationException(
                    "Unsupported provider for user info: " + provider);
        };
    }

    /**
     * Naively splits a full display name on the first space.  When no space is
     * present the entire string becomes the first name and the last name is
     * set to an empty string.
     */
    private String[] splitName(String fullName) {
        if (!StringUtils.hasText(fullName)) {
            return new String[]{"Unknown", ""};
        }
        int idx = fullName.indexOf(' ');
        if (idx < 0) {
            return new String[]{fullName, ""};
        }
        return new String[]{fullName.substring(0, idx), fullName.substring(idx + 1)};
    }
}

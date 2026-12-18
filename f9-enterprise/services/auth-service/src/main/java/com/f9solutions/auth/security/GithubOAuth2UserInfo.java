package com.f9solutions.auth.security;

import java.util.Map;

/**
 * Adapts the attribute map returned by GitHub's OAuth2 user endpoint to the
 * {@link OAuth2UserInfo} contract.
 *
 * <p>GitHub attribute reference:
 * <ul>
 *   <li>{@code id}         – numeric account identifier (returned as an Integer)</li>
 *   <li>{@code name}       – public display name (may be {@code null})</li>
 *   <li>{@code email}      – primary e-mail (may be {@code null} for private accounts)</li>
 *   <li>{@code avatar_url} – URL of the GitHub avatar</li>
 *   <li>{@code login}      – GitHub username, used as a fallback for display name</li>
 * </ul>
 */
public class GithubOAuth2UserInfo extends OAuth2UserInfo {

    public GithubOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    /**
     * GitHub's numeric account identifier, converted to a {@code String} so it
     * can be stored uniformly alongside Google's {@code sub} string.
     */
    @Override
    public String getId() {
        Object id = attributes.get("id");
        return id != null ? String.valueOf(id) : null;
    }

    /**
     * Returns the user's public display name.  Falls back to the GitHub login
     * (username) when the user has not set a display name.
     */
    @Override
    public String getName() {
        String name = (String) attributes.get("name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        // Fallback: use the GitHub login as the display name
        return (String) attributes.get("login");
    }

    /**
     * Returns the primary e-mail address.  May be {@code null} when the user
     * has set their email visibility to private on GitHub.
     */
    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    /** URL of the GitHub avatar image. */
    @Override
    public String getImageUrl() {
        return (String) attributes.get("avatar_url");
    }
}

package com.f9solutions.auth.security;

import java.util.Map;

/**
 * Abstraction over the provider-specific attribute maps returned by Google and
 * GitHub.  Concrete subclasses translate raw claim keys to a uniform API.
 */
public abstract class OAuth2UserInfo {

    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    /**
     * Returns the map of raw attributes as received from the OAuth2 provider.
     */
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /**
     * Returns the opaque, provider-specific user identifier (e.g. Google's
     * {@code sub} claim or GitHub's numeric {@code id}).
     */
    public abstract String getId();

    /**
     * Returns the user's display name as provided by the OAuth2 provider.
     */
    public abstract String getName();

    /**
     * Returns the user's e-mail address.  May be {@code null} when the
     * provider did not supply an e-mail (e.g. private GitHub accounts).
     */
    public abstract String getEmail();

    /**
     * Returns a URL pointing to the user's profile picture.
     * May be {@code null} when the provider does not supply one.
     */
    public abstract String getImageUrl();
}

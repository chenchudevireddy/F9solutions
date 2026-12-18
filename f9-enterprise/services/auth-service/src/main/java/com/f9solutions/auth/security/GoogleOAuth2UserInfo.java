package com.f9solutions.auth.security;

import java.util.Map;

/**
 * Adapts the attribute map returned by Google's OpenID Connect endpoint to the
 * {@link OAuth2UserInfo} contract.
 *
 * <p>Google claim reference:
 * <ul>
 *   <li>{@code sub}     – unique, stable identifier for the Google account</li>
 *   <li>{@code name}    – full display name</li>
 *   <li>{@code email}   – e-mail address</li>
 *   <li>{@code picture} – URL of the profile picture</li>
 * </ul>
 */
public class GoogleOAuth2UserInfo extends OAuth2UserInfo {

    public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    /** Google's stable account identifier ({@code sub} claim). */
    @Override
    public String getId() {
        return (String) attributes.get("sub");
    }

    /** Full name as registered in the Google account. */
    @Override
    public String getName() {
        return (String) attributes.get("name");
    }

    /** Verified e-mail address associated with the Google account. */
    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    /** URL of the Google profile picture. */
    @Override
    public String getImageUrl() {
        return (String) attributes.get("picture");
    }
}

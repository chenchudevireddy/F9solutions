package com.f9solutions.auth.security;

import com.f9solutions.auth.model.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * Spring Security {@link OAuth2User} implementation that wraps a persisted
 * {@link User} entity.  This is the principal object set in the
 * {@link org.springframework.security.core.context.SecurityContext} after a
 * successful OAuth2 login.
 */
@Getter
public class CustomOAuth2User implements OAuth2User {

    private final User user;
    private final Map<String, Object> attributes;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomOAuth2User(User user, Map<String, Object> attributes) {
        this.user       = user;
        this.attributes = attributes;
        this.authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
    }

    // ── OAuth2User contract ───────────────────────────────────────────────────

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Spring Security uses this as the "principal name".  We return the user's
     * e-mail so it is consistent with the local-login path.
     */
    @Override
    public String getName() {
        return user.getEmail();
    }

    // ── Convenience accessors ─────────────────────────────────────────────────

    public Long getUserId() {
        return user.getId();
    }

    public String getEmail() {
        return user.getEmail();
    }
}

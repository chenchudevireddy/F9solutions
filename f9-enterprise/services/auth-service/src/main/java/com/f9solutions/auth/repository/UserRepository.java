package com.f9solutions.auth.repository;

import com.f9solutions.auth.model.User;
import com.f9solutions.auth.model.User.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a user by their e-mail address. Used during local login and
     * token-based operations.
     */
    Optional<User> findByEmail(String email);

    /**
     * Looks up a user by OAuth2 provider and the opaque ID issued by that
     * provider. Used to link or retrieve existing SSO accounts.
     */
    Optional<User> findByProviderAndProviderId(Provider provider, String providerId);

    /**
     * Quick existence check used during registration to enforce unique e-mails
     * without loading the full entity.
     */
    boolean existsByEmail(String email);
}

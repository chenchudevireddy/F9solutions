package com.f9solutions.auth.repository;

import com.f9solutions.auth.model.RefreshToken;
import com.f9solutions.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Retrieves a refresh-token record by its opaque token string.
     * Returns empty when the token does not exist or has already been deleted.
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Removes all refresh tokens associated with the given user. Called during
     * logout and when rotating tokens for a user to invalidate all prior
     * sessions.
     */
    @Modifying
    void deleteByUser(User user);
}

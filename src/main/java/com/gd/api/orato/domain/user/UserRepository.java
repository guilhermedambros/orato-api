package com.gd.api.orato.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity.
 * Follows Interface Segregation Principle - only necessary methods.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    Optional<User> findByPasswordResetToken(String token);
    
    Optional<User> findByProviderAndProviderId(String provider, String providerId);
}

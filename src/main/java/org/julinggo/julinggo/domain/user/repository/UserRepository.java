package org.julinggo.julinggo.domain.user.repository;

import java.util.Optional;
import org.julinggo.julinggo.domain.user.entity.ProviderType;
import org.julinggo.julinggo.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByProviderAndProviderId(ProviderType provider, String providerId);
    
    Optional<User> findByEmail(String username);
}

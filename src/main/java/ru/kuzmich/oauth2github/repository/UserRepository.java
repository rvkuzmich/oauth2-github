package ru.kuzmich.oauth2github.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kuzmich.oauth2github.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByProviderIdAndProvider(String providerId, String provider);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

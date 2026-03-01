package ru.kuzmich.oauth2github.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import ru.kuzmich.oauth2github.model.Role;
import ru.kuzmich.oauth2github.model.User;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setProviderId("github-123");
        testUser.setProvider("github");
        testUser.setEmail("test@test.ru");
        testUser.setName("Test User");
        testUser.setLogin("testuser");
        testUser.setAvatarUrl("https://avatar.url/test.jpg");
        testUser.setRole(Role.USER);
        testUser.setCreatedDate(LocalDateTime.now());
        testUser.setLastLoginDate(LocalDateTime.now());
        testUser.setEnabled(true);

        entityManager.persist(testUser);
        entityManager.flush();
    }

    @Test
    void testFindByProviderIdAndProvider() {
        Optional<User> found = userRepository.findByProviderIdAndProvider("github-123", "github");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@test.ru");
        assertThat(found.get().getLogin()).isEqualTo("testuser");
    }

    @Test
    void testFindByProviderIdAndProviderNotFound() {
        Optional<User> found = userRepository.findByProviderIdAndProvider("nonexistent", "github");

        assertThat(found).isEmpty();
    }

    @Test
    void testFindByEmail() {
        Optional<User> found = userRepository.findByEmail("test@test.ru");

        assertThat(found).isPresent();
        assertThat(found.get().getProviderId()).isEqualTo("github-123");
    }

    @Test
    void testExistsByEmail() {
        boolean exists = userRepository.existsByEmail("test@test.ru");
        boolean notExists = userRepository.existsByEmail("nonexistent@test.ru");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void testUpdateUser() {
        Optional<User> found = userRepository.findByProviderIdAndProvider("github-123", "github");

        assertThat(found).isPresent();

        User user = found.get();
        user.setName("Updated Name");
        user.setLastLoginDate(LocalDateTime.now());

        userRepository.save(user);

        Optional<User> updated = userRepository.findByProviderIdAndProvider("github-123", "github");

        assertThat(updated).isPresent();
        assertThat(updated.get().getName()).isEqualTo("Updated Name");
    }

    @Test
    void testDeleteUser() {
        userRepository.delete(testUser);

        Optional<User> found = userRepository.findByProviderIdAndProvider("github-123", "github");

        assertThat(found).isEmpty();
    }
}

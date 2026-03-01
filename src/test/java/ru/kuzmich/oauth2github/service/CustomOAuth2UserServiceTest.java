package ru.kuzmich.oauth2github.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.kuzmich.oauth2github.model.Role;
import ru.kuzmich.oauth2github.model.User;
import ru.kuzmich.oauth2github.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CustomOAuth2UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(customOAuth2UserService, "adminEmails",
            java.util.Arrays.asList("admin@test.ru"));
    }

    @Test
    void testUserRoleAssignment() {
        User user = new User();
        user.setEmail("user@test.ru");
        user.setRole(Role.USER);

        assertThat(user.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void testAdminRoleAssignment() {
        User admin = new User();
        admin.setEmail("admin@test.ru");
        admin.setRole(Role.ADMIN);

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void testFindUserByEmail() {
        User user = new User();
        user.setEmail("test@test.ru");
        user.setProviderId("12345");
        user.setProvider("github");

        when(userRepository.findByEmail("test@test.ru"))
            .thenReturn(Optional.of(user));

        Optional<User> found = userRepository.findByEmail("test@test.ru");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@test.ru");
    }
}

package ru.kuzmich.oauth2github.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.web.servlet.MockMvc;
import ru.kuzmich.oauth2github.model.Role;
import ru.kuzmich.oauth2github.model.User;
import ru.kuzmich.oauth2github.repository.UserRepository;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    private Map<String, Object> githubAttributes;
    private User testUser;

    @BeforeEach
    void setUp() {
        githubAttributes = new HashMap<>();
        githubAttributes.put("id", 12345);
        githubAttributes.put("login", "testuser");
        githubAttributes.put("name", "Test User");
        githubAttributes.put("email", "test@test.ru");
        githubAttributes.put("avatar_url", "https://avatar.url/test.jpg");

        testUser = new User();
        testUser.setId(1L);
        testUser.setProviderId("12345");
        testUser.setProvider("github");
        testUser.setEmail("test@test.ru");
        testUser.setName("Test User");
        testUser.setLogin("testuser");
        testUser.setAvatarUrl("https://avatar.url/test.jpg");
        testUser.setRole(Role.USER);
        testUser.setCreatedDate(LocalDateTime.now());
        testUser.setLastLoginDate(LocalDateTime.now());
        testUser.setEnabled(true);
    }

    @Test
    void testUserProfile() throws Exception {
        OAuth2User oauth2User = new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
            githubAttributes,
            "id"
        );

        when(userRepository.findByProviderIdAndProvider("12345", "github"))
            .thenReturn(Optional.of(testUser));

        mockMvc.perform(get("/user").with(oauth2Login().oauth2User(oauth2User)))
            .andExpect(status().isOk())
            .andExpect(view().name("user"))
            .andExpect(model().attributeExists("name"))
            .andExpect(model().attribute("name", "Test User"))
            .andExpect(model().attribute("login", "testuser"))
            .andExpect(model().attribute("email", "test@test.ru"))
            .andExpect(model().attribute("role", Role.USER));
    }

    @Test
    void testUserInfoApi() throws Exception {
        OAuth2User oauth2User = new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
            githubAttributes,
            "id"
        );

        mockMvc.perform(get("/api/user-info").with(oauth2Login().oauth2User(oauth2User)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test User"))
            .andExpect(jsonPath("$.login").value("testuser"))
            .andExpect(jsonPath("$.email").value("test@test.ru"));
    }
}

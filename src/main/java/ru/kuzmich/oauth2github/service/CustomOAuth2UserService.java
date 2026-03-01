package ru.kuzmich.oauth2github.service;

import ru.kuzmich.oauth2github.model.Role;
import ru.kuzmich.oauth2github.model.User;
import ru.kuzmich.oauth2github.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    private final UserRepository userRepository;

    @Value("${app.admin-emails}")
    private List<String> adminEmails;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        logger.info("Loading OAuth2 user from provider: {}", userRequest.getClientRegistration().getRegistrationId());

        OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
        OAuth2User oAuth2User = delegate.loadUser(userRequest);

        try {
            return processOAuth2User(userRequest, oAuth2User);
        } catch (Exception ex) {
            logger.error("Error processing OAuth2 user: {}", ex.getMessage());
            throw new OAuth2AuthenticationException(ex.getMessage());
        }
    }

    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oAuth2User) {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        String providerId = getAttribute(oAuth2User, "id").toString();
        String email = getAttribute(oAuth2User, "email");
        String name = getAttribute(oAuth2User, "name");
        String login = getAttribute(oAuth2User, "login");
        String avatarUrl = getAttribute(oAuth2User, "avatar_url");

        logger.info("Processing user with providerId: {}, email: {}", providerId, email);

        Optional<User> userOptional = userRepository.findByProviderIdAndProvider(providerId, provider);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            logger.info("Existing user found: {}", user.getEmail());
            user.setLastLoginDate(LocalDateTime.now());
            user.setName(name);
            user.setAvatarUrl(avatarUrl);
            user.setLogin(login);
        } else {
            logger.info("Creating new user with email: {}", email);
            user = new User();
            user.setProviderId(providerId);
            user.setProvider(provider);
            user.setEmail(email);
            user.setName(name);
            user.setLogin(login);
            user.setAvatarUrl(avatarUrl);
            user.setCreatedDate(LocalDateTime.now());
            user.setLastLoginDate(LocalDateTime.now());

            // Определение роли на основе email
            Role role = determineRole(email);
            user.setRole(role);
            logger.info("Assigned role: {} to user: {}", role, email);
        }

        User savedUser = userRepository.save(user);
        logger.info("User saved/updated successfully: {}", savedUser.getEmail());

        return new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + savedUser.getRole().name())),
            oAuth2User.getAttributes(),
            "id"
        );
    }

    private Role determineRole(String email) {
        if (email != null && adminEmails.contains(email)) {
            return Role.ADMIN;
        }
        return Role.USER;
    }

    private String getAttribute(OAuth2User oAuth2User, String attributeName) {
        Map<String, Object> attributes = oAuth2User.getAttributes();
        Object value = attributes.get(attributeName);
        return value != null ? value.toString() : null;
    }
}

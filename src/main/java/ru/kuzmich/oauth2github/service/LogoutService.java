package ru.kuzmich.oauth2github.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler, LogoutSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(LogoutService.class);

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) {
        if (authentication instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
            String provider = oauthToken.getAuthorizedClientRegistrationId();
            logger.info("User logged out - Provider: {}, Name: {}",
                provider, authentication.getName());
        }
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) throws IOException {
        logger.info("Logout successful for user: {}",
            authentication != null ? authentication.getName() : "unknown");

        String redirectUri = UriComponentsBuilder.fromHttpUrl("http://localhost:8080/")
            .build().toUriString();

        response.sendRedirect(redirectUri);
    }
}

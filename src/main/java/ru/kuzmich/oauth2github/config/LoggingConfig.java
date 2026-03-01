package ru.kuzmich.oauth2github.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.authorization.event.AuthorizationGrantedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Configuration
public class LoggingConfig {

    private static final Logger logger = LoggerFactory.getLogger(LoggingConfig.class);

    @EventListener
    public void handleAuthenticationSuccess(AuthenticationSuccessEvent event) {
        Authentication authentication = event.getAuthentication();
        String username = authentication.getName();

        if (authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            String email = oauth2User.getAttribute("email");
            String login = oauth2User.getAttribute("login");

            logger.info("Successful login - User: {}, GitHub login: {}, Email: {}",
                username, login, email);
        } else {
            logger.info("Successful login - User: {}", username);
        }
    }

    @EventListener
    public void handleAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        Authentication authentication = event.getAuthentication();
        String username = authentication != null ? authentication.getName() : "unknown";
        String errorMessage = event.getException().getMessage();

        logger.error("Failed login attempt - User: {}, Error: {}", username, errorMessage);
    }

    @EventListener
    public void handleLogoutSuccess(LogoutSuccessEvent event) {
        Authentication authentication = event.getAuthentication();
        String username = authentication != null ? authentication.getName() : "unknown";

        logger.info("User logged out - User: {}", username);
    }

    @EventListener
    public void handleAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        Object request = event.getSource();
        Authentication authentication = event.getAuthentication().get();

        String username = authentication != null ? authentication.getName() : "unknown";

        String resource = "unknown";
        if (request != null) {
            resource = request.toString();
        }

        String reason = "Access Denied";
        if (event.getAuthorizationDecision() != null) {
            reason = event.getAuthorizationDecision().toString();
        }

        logger.warn("Access denied - User: {}, Resource: {}, Reason: {}",
            username, resource, reason);
    }

    @EventListener
    public void handleAuthorizationGranted(AuthorizationGrantedEvent<?> event) {
        if (logger.isDebugEnabled()) {
            Authentication authentication = event.getAuthentication().get();
            Object request = event.getSource();

            String username = authentication != null ? authentication.getName() : "unknown";
            String resource = request != null ? request.toString() : "unknown";

            logger.debug("Access granted - User: {}, Resource: {}", username, resource);
        }
    }
}

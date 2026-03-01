package ru.kuzmich.oauth2github.controller;

import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import ru.kuzmich.oauth2github.model.User;
import ru.kuzmich.oauth2github.repository.UserRepository;

@Controller
@RequiredArgsConstructor
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserRepository userRepository;

    @GetMapping("/user")
    public String userProfile(@AuthenticationPrincipal OAuth2User principal, Model model) {
        String login = principal.getAttribute("login");
        String name = principal.getAttribute("name");
        String email = principal.getAttribute("email");
        String avatarUrl = principal.getAttribute("avatar_url");
        Integer id = principal.getAttribute("id");

        logger.info("Accessing user profile for: {}", login);

        if (id == null) {
            return "error";
        }
        String providerId = id.toString();
        User user = userRepository.findByProviderIdAndProvider(providerId, "github")
            .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("name", name);
        model.addAttribute("login", login);
        model.addAttribute("id", id);
        model.addAttribute("email", email);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("role", user.getRole());

        return "user";
    }

    @GetMapping("/api/user-info")
    @ResponseBody
    public Map<String, Object> getUserInfo(@AuthenticationPrincipal OAuth2User principal) {
        Map<String, Object> userInfo = new HashMap<>();
        if (principal != null) {
            String login = principal.getAttribute("login");
            String name = principal.getAttribute("name");
            String email = principal.getAttribute("email");

            userInfo.put("name", name);
            userInfo.put("login", login);
            userInfo.put("email", email);

            logger.debug("User info retrieved for: {}", login);
        } else {
            logger.warn("Attempted to get user info for unauthenticated user");
        }
        return userInfo;
    }

    @GetMapping("/user/activity")
    @ResponseBody
    public Map<String, Object> getUserActivity(@AuthenticationPrincipal OAuth2User principal) {
        Map<String, Object> activity = new HashMap<>();

        if (principal != null) {
            String login = principal.getAttribute("login");
            Integer id = principal.getAttribute("id");

            logger.info("Fetching activity for user: {}", login);

            activity.put("login", login);
            activity.put("id", id);
            activity.put("lastActivity", "2024-01-01");
            activity.put("status", "active");

            logger.debug("User activity retrieved - login: {}, id: {}", login, id);
        } else {
            logger.warn("Unauthenticated user attempted to fetch activity");
            activity.put("error", "User not authenticated");
        }

        return activity;
    }
}

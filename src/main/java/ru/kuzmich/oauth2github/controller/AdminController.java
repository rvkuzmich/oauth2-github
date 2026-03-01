package ru.kuzmich.oauth2github.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.kuzmich.oauth2github.model.User;
import ru.kuzmich.oauth2github.repository.UserRepository;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private final UserRepository userRepository;

    @GetMapping
    public String adminPanel(@AuthenticationPrincipal OAuth2User principal, Model model) {
        String login = principal.getAttribute("login");
        logger.info("Admin panel accessed by: {}", login);

        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("adminName", principal.getAttribute("name"));

        logger.debug("Total users retrieved: {}", users.size());

        return "admin";
    }

    @GetMapping("/stats")
    public String adminStats(@AuthenticationPrincipal OAuth2User principal, Model model) {
        String login = principal.getAttribute("login");
        logger.info("Admin stats accessed by: {}", login);

        long totalUsers = userRepository.count();
        model.addAttribute("totalUsers", totalUsers);

        logger.info("Total users in system: {}", totalUsers);

        return "admin-stats";
    }
}
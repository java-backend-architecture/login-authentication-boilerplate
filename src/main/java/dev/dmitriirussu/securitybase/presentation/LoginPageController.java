package dev.dmitriirussu.securitybase.presentation;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginPageController {

    @GetMapping("/login")
    String login(
            CsrfToken csrf, Model model,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout
    ) {
        model.addAttribute("csrf", csrf);
        model.addAttribute("error", error != null ? "Invalid email or password" : null);
        model.addAttribute("logout", logout != null);
        return "login";
    }
}

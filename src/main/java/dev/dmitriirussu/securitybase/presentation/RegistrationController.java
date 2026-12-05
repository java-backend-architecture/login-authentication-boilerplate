package dev.dmitriirussu.securitybase.presentation;

import dev.dmitriirussu.securitybase.application.RegistrationService;
import dev.dmitriirussu.securitybase.application.form.RegistrationForm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/register")
public class RegistrationController {
    private final RegistrationService service;

    @GetMapping
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("form", new RegistrationForm("", "", ""));
        model.addAttribute("csrf", csrf);
        return "register";
    }

    @PostMapping
    String submit(@ModelAttribute("form") RegistrationForm form, Model model, CsrfToken csrf) {

        String error = switch (service.register(form)) {
            case OK -> null;
            case PASSWORDS_MISMATCH -> "Passwords do not match";
            case INVALID -> "Email must not be empty";
            case EMAIL_TAKEN -> "This email is already registered";
        };

        if (error == null) {
            return "redirect:/login";
        }

        model.addAttribute("csrf", csrf);
        model.addAttribute("error", error);
        return "register";
    }
}

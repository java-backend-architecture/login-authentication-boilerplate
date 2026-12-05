package dev.dmitriirussu.securitybase.presentation;

import dev.dmitriirussu.securitybase.application.PasswordChangeService;
import dev.dmitriirussu.securitybase.application.form.PasswordChangeForm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/password")
public class PasswordChangeController {
    private final PasswordChangeService service;

    @GetMapping
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("csrf", csrf);
        return "change-password";
    }

    @PostMapping
    String submit(
            @ModelAttribute("form") PasswordChangeForm form,
            Model model,
            CsrfToken csrf,
            RedirectAttributes redirect
    ) {
        String error = switch (service.change(form)) {
            case OK -> null;
            case WRONG_OLD_PASSWORD -> "Current password is incorrect";
            case PASSWORDS_MISMATCH -> "New passwords do not match";
            case TOO_SHORT -> "Password must be at least 8 characters";
        };

        if (error == null) {
            redirect.addFlashAttribute("message", "Password changed");
            return "redirect:/";
        }

        model.addAttribute("csrf", csrf);
        model.addAttribute("error", error);
        return "change-password";
    }
}


package dev.dmitriirussu.securitybase.presentation;

import dev.dmitriirussu.securitybase.application.AccountLoginsService;
import dev.dmitriirussu.securitybase.application.result.RemoveLoginResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/logins")
public class AccountLoginsController {
    private final AccountLoginsService service;

    @GetMapping("/add")
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("csrf", csrf);
        return "add-login";
    }

    @PostMapping("/add")
    String add(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam String login,
            Model model,
            CsrfToken csrf
    ) {
        String error = switch (service.add(user.getUsername(), login)) {
            case OK -> null;
            case TAKEN -> "This login is already taken";
            case INVALID -> "Login must not be empty";
        };

        if (error == null) {
            return "redirect:/";
        }

        model.addAttribute("csrf", csrf);
        model.addAttribute("login", login);
        model.addAttribute("error", error);
        return "add-login";
    }

    @PostMapping("/delete")
    String delete(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam String login,
            RedirectAttributes redirect
    ) {
        if (service.remove(user.getUsername(), login) == RemoveLoginResult.LAST_LOGIN) {
            redirect.addFlashAttribute("error", "The last login cannot be removed");
        }
        return "redirect:/";
    }
}

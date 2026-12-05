package dev.dmitriirussu.securitybase.presentation;

import dev.dmitriirussu.securitybase.application.AccountLoginsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AccountController {
    private final AccountLoginsService loginsService;

    @GetMapping("/")
    String account(
            @AuthenticationPrincipal UserDetails user,
            Model model,
            CsrfToken csrf
    ) {
        model.addAttribute("userId", user.getUsername());
        model.addAttribute(
                "roles",
                user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
        model.addAttribute("logins", loginsService.logins(user.getUsername()));
        model.addAttribute("csrf", csrf);
        return "me";
    }
}


package dev.dmitriirussu.securitybase.application;

import dev.dmitriirussu.securitybase.application.result.PasswordChangeResult;
import dev.dmitriirussu.securitybase.application.form.PasswordChangeForm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PasswordChangeService {

    private static final int MIN_LENGTH = 8;

    private final JdbcUserDetailsManager users;
    private final PasswordEncoder passwordEncoder;

    public PasswordChangeResult change(PasswordChangeForm form) {

        if (!form.newPassword().equals(form.confirmPassword())) {
            return PasswordChangeResult.PASSWORDS_MISMATCH;
        }

        if (form.newPassword().length() < MIN_LENGTH) {
            return PasswordChangeResult.TOO_SHORT;
        }

        try {
            /*Standard flow: the manager takes the account (UUID) from the SecurityContext
            and re-checks the old password through its own AuthenticationManager
            (see SecurityConfig). It does not encode, so the new hash is built here.*/
            users.changePassword(
                    form.oldPassword(),
                    Objects.requireNonNull(
                            passwordEncoder.encode(form.newPassword())
                    )
            );
            return PasswordChangeResult.OK;
        } catch (BadCredentialsException e) {
            return PasswordChangeResult.WRONG_OLD_PASSWORD;
        }
    }
}


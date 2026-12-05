package dev.dmitriirussu.securitybase.application;

import dev.dmitriirussu.securitybase.application.result.RegistrationResult;
import dev.dmitriirussu.securitybase.application.support.Logins;
import dev.dmitriirussu.securitybase.application.form.RegistrationForm;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final JdbcClient jdbc;
    private final JdbcUserDetailsManager users;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RegistrationResult register(RegistrationForm form) {
        if (!form.password().equals(form.confirmPassword())) {
            return RegistrationResult.PASSWORDS_MISMATCH;
        }

        /*Validate before anything is written, otherwise an early return would commit
        a user without a login.*/
        String normalized = Logins.normalize(form.email());
        if (normalized.isEmpty()) {
            return RegistrationResult.INVALID;
        }

        // The account key is generated here; the login is stored separately in logins.
        String userId = UUID.randomUUID().toString();

        users.createUser(User.withUsername(userId)
                .password(passwordEncoder.encode(form.password()))
                .authorities("ROLE_USER")
                .build());

        try {
            jdbc.sql("insert into logins (login, user_id) values (:login, :userId)")
                    .param("login", normalized)
                    .param("userId", userId)
                    .update();
            return RegistrationResult.OK;
        } catch (DuplicateKeyException e) {
            /*The exception is swallowed, so the rollback of the already inserted
            users/authorities rows has to be requested manually.*/
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return RegistrationResult.EMAIL_TAKEN;
        }
    }
}

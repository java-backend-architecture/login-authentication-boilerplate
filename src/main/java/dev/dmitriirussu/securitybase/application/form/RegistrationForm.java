package dev.dmitriirussu.securitybase.application.form;

public record RegistrationForm(
        String email,
        String password,
        String confirmPassword
) {}

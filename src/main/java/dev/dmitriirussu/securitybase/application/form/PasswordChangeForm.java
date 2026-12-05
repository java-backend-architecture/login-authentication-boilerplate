package dev.dmitriirussu.securitybase.application.form;

public record PasswordChangeForm(
        String oldPassword,
        String newPassword,
        String confirmPassword
) {}

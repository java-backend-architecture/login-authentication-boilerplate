package dev.dmitriirussu.securitybase.application.result;

public enum PasswordChangeResult {
    OK,
    WRONG_OLD_PASSWORD,
    PASSWORDS_MISMATCH,
    TOO_SHORT
}

package dev.dmitriirussu.securitybase.application.support;

import java.util.Locale;

public final class Logins {

    private Logins() {}

    /*Locale.ROOT is essential: with a Turkish default locale "I".toLowerCase()
    gives a dotless "ı", and "INFO@x.com" would not match "info@x.com".*/
    public static String normalize(String raw) {
        return raw == null ? "" : raw.strip().toLowerCase(Locale.ROOT);
    }
}

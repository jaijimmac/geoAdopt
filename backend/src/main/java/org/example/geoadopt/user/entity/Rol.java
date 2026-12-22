package org.example.geoadopt.user.entity;

import java.util.Locale;

public enum Rol {
    USUARIO,
    REFUGIO,
    ADMIN;

    public String texto() {
        return name().toLowerCase(Locale.ROOT);
    }
}

package org.example.geoadopt.report.entity;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public enum EstadoReporte {
    ENVIADO,
    ASIGNADO,
    EN_RESCATE,
    RESCATADO,
    CERRADO;

    public static final Set<EstadoReporte> ABIERTOS =
            Collections.unmodifiableSet(EnumSet.of(ENVIADO, ASIGNADO, EN_RESCATE));

    public String texto() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static EstadoReporte desdeTexto(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

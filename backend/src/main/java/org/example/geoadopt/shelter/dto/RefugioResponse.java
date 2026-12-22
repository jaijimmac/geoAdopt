package org.example.geoadopt.shelter.dto;

import java.math.BigDecimal;

public record RefugioResponse(
        Integer id,
        String nombre,
        String cif,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        Integer capacidadMax,
        boolean verificado
) {
}

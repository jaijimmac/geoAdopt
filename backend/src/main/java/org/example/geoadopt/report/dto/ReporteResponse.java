package org.example.geoadopt.report.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ReporteResponse(
        Integer id,
        Integer idUsuario,
        Integer idRefugio,
        String nombreRefugio,
        String especie,
        String descripcion,
        BigDecimal latitud,
        BigDecimal longitud,
        String estado,
        OffsetDateTime fecha,
        List<String> fotos
) {
}

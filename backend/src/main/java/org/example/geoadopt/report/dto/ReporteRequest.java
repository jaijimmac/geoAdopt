package org.example.geoadopt.report.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReporteRequest(

        @NotNull(message = "es obligatorio")
        Integer idUsuario,

        @NotBlank(message = "es obligatoria")
        @Size(max = 50, message = "no puede superar 50 caracteres")
        String especie,

        @Size(max = 2000, message = "no puede superar 2000 caracteres")
        String descripcion,

        @NotNull(message = "es obligatoria (RN-02)")
        @DecimalMin(value = "-90", message = "debe estar entre -90 y 90")
        @DecimalMax(value = "90", message = "debe estar entre -90 y 90")
        BigDecimal latitud,

        @NotNull(message = "es obligatoria (RN-02)")
        @DecimalMin(value = "-180", message = "debe estar entre -180 y 180")
        @DecimalMax(value = "180", message = "debe estar entre -180 y 180")
        BigDecimal longitud,

        List<@NotBlank(message = "no puede estar vacía") @Size(max = 500, message = "no puede superar 500 caracteres") String> fotos
) {
}

package org.example.geoadopt.shelter.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RefugioRequest(

        @NotBlank(message = "es obligatorio")
        @Size(max = 150, message = "no puede superar 150 caracteres")
        String nombre,

        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "[A-Za-z]\\d{7}[A-Za-z0-9]", message = "debe tener una letra, 7 números y un dígito o letra de control")
        String cif,

        @NotBlank(message = "es obligatoria")
        @Size(max = 255, message = "no puede superar 255 caracteres")
        String direccion,

        @NotNull(message = "es obligatoria")
        @DecimalMin(value = "-90", message = "debe estar entre -90 y 90")
        @DecimalMax(value = "90", message = "debe estar entre -90 y 90")
        BigDecimal latitud,

        @NotNull(message = "es obligatoria")
        @DecimalMin(value = "-180", message = "debe estar entre -180 y 180")
        @DecimalMax(value = "180", message = "debe estar entre -180 y 180")
        BigDecimal longitud,

        @NotNull(message = "es obligatoria")
        @Positive(message = "debe ser mayor que 0")
        Integer capacidadMax
) {
}

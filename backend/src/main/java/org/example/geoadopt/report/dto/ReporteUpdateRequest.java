package org.example.geoadopt.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReporteUpdateRequest(

        @NotBlank(message = "es obligatoria")
        @Size(max = 50, message = "no puede superar 50 caracteres")
        String especie,

        @Size(max = 2000, message = "no puede superar 2000 caracteres")
        String descripcion
) {
}

package org.example.geoadopt.user.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroRequest(

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "es obligatorio")
        @Email(message = "no es un email válido")
        @Size(max = 150, message = "no puede superar 150 caracteres")
        String email,

        @NotBlank(message = "es obligatoria")
        @Size(min = 8, message = "debe tener al menos 8 caracteres")
        String password,

        @Size(max = 20, message = "no puede superar 20 caracteres")
        String telefono,

        @NotNull(message = "es obligatorio")
        @AssertTrue(message = "debes aceptar la política de privacidad")
        Boolean aceptaPrivacidad
) {
}

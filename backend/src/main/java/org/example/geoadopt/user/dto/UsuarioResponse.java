package org.example.geoadopt.user.dto;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String email,
        String telefono,
        String rol
) {
}

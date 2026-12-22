package org.example.geoadopt.common.security;

import org.example.geoadopt.user.entity.Rol;
import org.springframework.security.oauth2.jwt.Jwt;

public record UsuarioSesion(Integer id, Rol rol) {
    public static UsuarioSesion de(Jwt token) {
        return new UsuarioSesion(Integer.valueOf(token.getSubject()), Rol.valueOf(token.getClaimAsString("rol")));
    }

    public boolean esAdmin() {
        return rol == Rol.ADMIN;
    }

    public boolean esAdminOEs(Integer idUsuario) {
        return esAdmin() || id.equals(idUsuario);
    }
}

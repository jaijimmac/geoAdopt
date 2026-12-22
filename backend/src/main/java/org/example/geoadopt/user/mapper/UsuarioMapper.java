package org.example.geoadopt.user.mapper;

import org.example.geoadopt.user.dto.UsuarioResponse;
import org.example.geoadopt.user.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {
    public UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol().texto()
        );
    }
}

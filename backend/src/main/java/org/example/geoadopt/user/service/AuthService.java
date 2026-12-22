package org.example.geoadopt.user.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.common.security.TokenService;
import org.example.geoadopt.user.dto.LoginRequest;
import org.example.geoadopt.user.dto.LoginResponse;
import org.example.geoadopt.user.dto.RegistroRequest;
import org.example.geoadopt.user.dto.UsuarioResponse;
import org.example.geoadopt.user.entity.Rol;
import org.example.geoadopt.user.entity.Usuario;
import org.example.geoadopt.user.mapper.UsuarioMapper;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    static final int MAX_BYTES_PASSWORD = 72;

    private final UsuarioRepository repositorio;
    private final UsuarioMapper mapper;
    private final PasswordEncoder codificador;
    private final TokenService tokens;

    public AuthService(UsuarioRepository repositorio, UsuarioMapper mapper,
                       PasswordEncoder codificador, TokenService tokens) {
        this.repositorio = repositorio;
        this.mapper = mapper;
        this.codificador = codificador;
        this.tokens = tokens;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_PASSWORD) {
            throw ApiException.peticionIncorrecta("La contraseña es demasiado larga");
        }
        String email = normalizar(datos.email());
        if (repositorio.existsByEmail(email)) {
            throw ApiException.conflicto("Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(codificador.encode(datos.password()));
        usuario.setTelefono(datos.telefono() == null || datos.telefono().isBlank() ? null : datos.telefono().trim());
        usuario.setRol(Rol.USUARIO);
        return mapper.aRespuesta(repositorio.save(usuario));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest datos) {
        return repositorio.findByEmail(normalizar(datos.email()))
                .filter(usuario -> codificador.matches(datos.password(), usuario.getPasswordHash()))
                .map(usuario -> new LoginResponse(tokens.generar(usuario), mapper.aRespuesta(usuario)))
                .orElseThrow(() -> ApiException.noAutenticado("Email o contraseña incorrectos"));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Integer id) {
        return repositorio.findById(id)
                .map(mapper::aRespuesta)
                .orElseThrow(() -> ApiException.noAutenticado("Sesión caducada o token no válido"));
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

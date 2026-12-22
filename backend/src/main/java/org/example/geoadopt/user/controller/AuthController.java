package org.example.geoadopt.user.controller;

import jakarta.validation.Valid;

import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.user.dto.LoginRequest;
import org.example.geoadopt.user.dto.LoginResponse;
import org.example.geoadopt.user.dto.RegistroRequest;
import org.example.geoadopt.user.dto.UsuarioResponse;
import org.example.geoadopt.user.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(datos));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }

    @GetMapping("/yo")
    public UsuarioResponse yo(@AuthenticationPrincipal Jwt token) {
        return servicio.obtener(UsuarioSesion.de(token).id());
    }
}

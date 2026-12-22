package org.example.geoadopt.report.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.service.ReporteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {
    private final ReporteService servicio;

    public ReporteController(ReporteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ReporteResponse> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idUsuario,
            @AuthenticationPrincipal Jwt token) {
        return servicio.listar(estado, idUsuario, UsuarioSesion.de(token));
    }

    @GetMapping("/{id}")
    public ReporteResponse obtener(@PathVariable Integer id, @AuthenticationPrincipal Jwt token) {
        return servicio.obtener(id, UsuarioSesion.de(token));
    }

    @PostMapping
    public ResponseEntity<ReporteResponse> crear(@Valid @RequestBody ReporteRequest datos,
                                                 @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos, UsuarioSesion.de(token)));
    }

    @PutMapping("/{id}")
    public ReporteResponse modificar(@PathVariable Integer id, @Valid @RequestBody ReporteUpdateRequest datos,
                                     @AuthenticationPrincipal Jwt token) {
        return servicio.modificar(id, datos, UsuarioSesion.de(token));
    }

    @DeleteMapping("/{id}")
    public ReporteResponse cancelar(@PathVariable Integer id, @AuthenticationPrincipal Jwt token) {
        return servicio.cancelar(id, UsuarioSesion.de(token));
    }
}

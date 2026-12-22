package org.example.geoadopt.shelter.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.service.ReporteService;
import org.example.geoadopt.shelter.dto.RefugioRequest;
import org.example.geoadopt.shelter.dto.RefugioResponse;
import org.example.geoadopt.shelter.service.RefugioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/refugios")
public class RefugioController {
    private final RefugioService servicio;
    private final ReporteService reportes;

    public RefugioController(RefugioService servicio, ReporteService reportes) {
        this.servicio = servicio;
        this.reportes = reportes;
    }

    @GetMapping
    public List<RefugioResponse> listar(@RequestParam(required = false) Boolean verificado,
                                        @AuthenticationPrincipal Jwt token) {
        return servicio.listar(verificado, sesionOpcional(token));
    }

    @GetMapping("/{id}")
    public RefugioResponse obtener(@PathVariable Integer id, @AuthenticationPrincipal Jwt token) {
        return servicio.obtener(id, sesionOpcional(token));
    }

    @GetMapping("/{id}/reportes")
    public List<ReporteResponse> reportes(@PathVariable Integer id,
                                          @RequestParam(required = false) String estado,
                                          @AuthenticationPrincipal Jwt token) {
        return reportes.listarDeRefugio(id, estado, UsuarioSesion.de(token));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USUARIO', 'REFUGIO')")
    public ResponseEntity<RefugioResponse> crear(@Valid @RequestBody RefugioRequest datos,
                                                 @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos, UsuarioSesion.de(token)));
    }

    @PutMapping("/{id}")
    public RefugioResponse modificar(@PathVariable Integer id, @Valid @RequestBody RefugioRequest datos,
                                     @AuthenticationPrincipal Jwt token) {
        return servicio.modificar(id, datos, UsuarioSesion.de(token));
    }

    @PatchMapping("/{id}/verificar")
    @PreAuthorize("hasRole('ADMIN')")
    public RefugioResponse verificar(@PathVariable Integer id) {
        return servicio.verificar(id);
    }

    @DeleteMapping("/{id}")
    public RefugioResponse borrar(@PathVariable Integer id, @AuthenticationPrincipal Jwt token) {
        return servicio.borrar(id, UsuarioSesion.de(token));
    }

    private static UsuarioSesion sesionOpcional(Jwt token) {
        return token == null ? null : UsuarioSesion.de(token);
    }
}

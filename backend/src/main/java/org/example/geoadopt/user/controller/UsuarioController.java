package org.example.geoadopt.user.controller;

import java.util.List;

import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.service.ReporteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final ReporteService reportes;

    public UsuarioController(ReporteService reportes) {
        this.reportes = reportes;
    }

    @GetMapping("/{id}/reportes")
    public List<ReporteResponse> reportes(@PathVariable Integer id,
                                          @RequestParam(required = false) String estado,
                                          @AuthenticationPrincipal Jwt token) {
        return reportes.listarDeUsuario(id, estado, UsuarioSesion.de(token));
    }
}

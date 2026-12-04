package org.example.geoadopt.report.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.report.mapper.ReporteMapper;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ReporteServiceTest {
    private ReporteRepository repositorio;
    private ReporteService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ReporteRepository.class);
        servicio = new ReporteService(repositorio, new ReporteMapper());
        when(repositorio.existeUsuario(anyInt())).thenReturn(true);
        when(repositorio.save(any(Reporte.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static ReporteRequest peticion(List<String> fotos) {
        return new ReporteRequest(1, "Perro", "Prueba",
                new BigDecimal("37.3891"), new BigDecimal("-5.9845"), fotos);
    }

    @Test
    void rn02SinFotosDevuelve400() {
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of())));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertTrue(e.getMessage().contains("RN-02"));
        verify(repositorio, never()).save(any());
    }

    @Test
    void rn01ConTresAbiertosDevuelve409() {
        when(repositorio.countByIdUsuarioAndEstadoIn(any(), anyCollection())).thenReturn(3L);
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of("https://x/1.jpg"))));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertTrue(e.getMessage().contains("RN-01"));
    }

    @Test
    void rn03AsignaElRefugioMasCercano() {
        when(repositorio.buscarRefugioMasCercanoConPlazas(any(), any())).thenReturn(Optional.of(1));
        ReporteResponse r = servicio.crear(peticion(List.of("https://x/1.jpg")));
        assertEquals(1, r.idRefugio());
        assertEquals("asignado", r.estado());
    }

    @Test
    void rn03SinRefugioQuedaEnviado() {
        when(repositorio.buscarRefugioMasCercanoConPlazas(any(), any())).thenReturn(Optional.empty());
        ReporteResponse r = servicio.crear(peticion(List.of("https://x/1.jpg")));
        assertEquals("enviado", r.estado());
    }

    @Test
    void usuarioInexistenteDevuelve400() {
        when(repositorio.existeUsuario(anyInt())).thenReturn(false);
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of("https://x/1.jpg"))));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void reporteInexistenteDevuelve404() {
        when(repositorio.findById(999)).thenReturn(Optional.empty());
        ApiException e = assertThrows(ApiException.class, () -> servicio.obtener(999));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void noSeModificaUnReporteEnRescate() {
        Reporte reporte = new Reporte();
        reporte.setEstado(EstadoReporte.EN_RESCATE);
        when(repositorio.findById(4)).thenReturn(Optional.of(reporte));
        ApiException e = assertThrows(ApiException.class,
                () -> servicio.modificar(4, new ReporteUpdateRequest("Gato", "x")));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void noSeCancelaUnReporteCerrado() {
        Reporte reporte = new Reporte();
        reporte.setEstado(EstadoReporte.CERRADO);
        when(repositorio.findById(5)).thenReturn(Optional.of(reporte));
        ApiException e = assertThrows(ApiException.class, () -> servicio.cancelar(5));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }
}

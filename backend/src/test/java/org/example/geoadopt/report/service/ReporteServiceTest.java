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
import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.report.mapper.ReporteMapper;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.example.geoadopt.shelter.entity.Refugio;
import org.example.geoadopt.shelter.repository.RefugioRepository;
import org.example.geoadopt.user.entity.Rol;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ReporteServiceTest {
    private ReporteRepository repositorio;
    private static final UsuarioSesion CARLOS = new UsuarioSesion(1, Rol.USUARIO);
    private static final UsuarioSesion LAURA = new UsuarioSesion(2, Rol.USUARIO);
    private static final UsuarioSesion PATITAS = new UsuarioSesion(3, Rol.REFUGIO);
    private static final UsuarioSesion ADMIN = new UsuarioSesion(5, Rol.ADMIN);

    private RefugioRepository refugios;
    private UsuarioRepository usuarios;
    private ReporteService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ReporteRepository.class);
        refugios = mock(RefugioRepository.class);
        usuarios = mock(UsuarioRepository.class);
        servicio = new ReporteService(repositorio, refugios, usuarios, new ReporteMapper());
        when(usuarios.existsById(anyInt())).thenReturn(true);
        when(repositorio.save(any(Reporte.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static ReporteRequest peticion(List<String> fotos) {
        return new ReporteRequest("Perro", "Prueba",
                new BigDecimal("37.3891"), new BigDecimal("-5.9845"), fotos);
    }

    @Test
    void rn02SinFotosDevuelve400() {
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of()), CARLOS));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertTrue(e.getMessage().contains("RN-02"));
        verify(repositorio, never()).save(any());
    }

    @Test
    void rn01ConTresAbiertosDevuelve409() {
        when(repositorio.countByIdUsuarioAndEstadoIn(any(), anyCollection())).thenReturn(3L);
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of("https://x/1.jpg")), CARLOS));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertTrue(e.getMessage().contains("RN-01"));
    }

    @Test
    void rn03AsignaElRefugioMasCercano() {
        when(repositorio.buscarRefugioMasCercanoConPlazas(any(), any())).thenReturn(Optional.of(1));
        when(refugios.findById(1)).thenReturn(Optional.of(patitas()));
        ReporteResponse r = servicio.crear(peticion(List.of("https://x/1.jpg")), CARLOS);
        assertEquals(1, r.idUsuario());
        assertEquals(1, r.idRefugio());
        assertEquals("Refugio Patitas", r.nombreRefugio());
        assertEquals("asignado", r.estado());
    }

    @Test
    void rn03SinRefugioQuedaEnviado() {
        when(repositorio.buscarRefugioMasCercanoConPlazas(any(), any())).thenReturn(Optional.empty());
        ReporteResponse r = servicio.crear(peticion(List.of("https://x/1.jpg")), CARLOS);
        assertEquals("enviado", r.estado());
    }

    @Test
    void usuarioDelTokenBorradoDevuelve401() {
        when(usuarios.existsById(anyInt())).thenReturn(false);
        ApiException e = assertThrows(ApiException.class, () -> servicio.crear(peticion(List.of("https://x/1.jpg")), CARLOS));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    }

    @Test
    void reporteInexistenteDevuelve404() {
        when(repositorio.findById(999)).thenReturn(Optional.empty());
        ApiException e = assertThrows(ApiException.class, () -> servicio.obtener(999, CARLOS));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void noSeModificaUnReporteEnRescate() {
        Reporte reporte = deCarlos();
        reporte.setEstado(EstadoReporte.EN_RESCATE);
        when(repositorio.findById(4)).thenReturn(Optional.of(reporte));
        ApiException e = assertThrows(ApiException.class,
                () -> servicio.modificar(4, new ReporteUpdateRequest("Gato", "x"), CARLOS));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void noSeCancelaUnReporteCerrado() {
        Reporte reporte = deCarlos();
        reporte.setEstado(EstadoReporte.CERRADO);
        when(repositorio.findById(5)).thenReturn(Optional.of(reporte));
        ApiException e = assertThrows(ApiException.class, () -> servicio.cancelar(5, CARLOS));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void soloLoVenSuAutorSuRefugioYElAdministrador() {
        Reporte reporte = deCarlos();
        reporte.setRefugio(patitas());
        when(repositorio.findById(1)).thenReturn(Optional.of(reporte));

        for (UsuarioSesion permitido : List.of(CARLOS, PATITAS, ADMIN)) {
            assertEquals(1, servicio.obtener(1, permitido).idUsuario());
        }
        ApiException e = assertThrows(ApiException.class, () -> servicio.obtener(1, LAURA));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    @Test
    void nadieCancelaElReporteDeOtroUsuario() {
        when(repositorio.findById(1)).thenReturn(Optional.of(deCarlos()));
        ApiException e = assertThrows(ApiException.class, () -> servicio.cancelar(1, LAURA));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
        verify(repositorio, never()).save(any());
    }

    @Test
    void unUsuarioNoListaLosReportesDeOtro() {
        ApiException e = assertThrows(ApiException.class, () -> servicio.listar(null, 1, LAURA));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
    }

    private static Reporte deCarlos() {
        Reporte reporte = new Reporte();
        reporte.setIdUsuario(CARLOS.id());
        return reporte;
    }

    private static Refugio patitas() {
        Refugio refugio = new Refugio();
        refugio.setId(1);
        refugio.setIdUsuario(PATITAS.id());
        refugio.setNombre("Refugio Patitas");
        return refugio;
    }
}

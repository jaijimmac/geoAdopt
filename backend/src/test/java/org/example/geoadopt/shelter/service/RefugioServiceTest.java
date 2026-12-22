package org.example.geoadopt.shelter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.example.geoadopt.shelter.dto.RefugioRequest;
import org.example.geoadopt.shelter.entity.Refugio;
import org.example.geoadopt.shelter.mapper.RefugioMapper;
import org.example.geoadopt.shelter.repository.RefugioRepository;
import org.example.geoadopt.user.entity.Rol;
import org.example.geoadopt.user.entity.Usuario;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;

class RefugioServiceTest {
    private static final UsuarioSesion GESTOR = new UsuarioSesion(3, Rol.REFUGIO);
    private static final UsuarioSesion OTRO = new UsuarioSesion(4, Rol.REFUGIO);
    private static final UsuarioSesion ADMIN = new UsuarioSesion(5, Rol.ADMIN);

    private RefugioRepository refugios;
    private ReporteRepository reportes;
    private UsuarioRepository usuarios;
    private RefugioService servicio;
    private Refugio refugio;

    @BeforeEach
    void preparar() {
        refugios = mock(RefugioRepository.class);
        reportes = mock(ReporteRepository.class);
        usuarios = mock(UsuarioRepository.class);
        servicio = new RefugioService(refugios, reportes, usuarios, new RefugioMapper());
        refugio = new Refugio();
        refugio.setId(1);
        refugio.setIdUsuario(GESTOR.id());
        when(refugios.findById(1)).thenReturn(Optional.of(refugio));
        when(refugios.save(any(Refugio.class))).thenAnswer(i -> i.getArgument(0));
        when(usuarios.existsById(any())).thenReturn(true);
    }

    private static RefugioRequest datos(int capacidad) {
        return new RefugioRequest("Refugio", "B12345678", "Calle 1",
                new BigDecimal("37.1"), new BigDecimal("-5.9"), capacidad);
    }

    private static void falla(HttpStatus esperado, Executable accion) {
        assertEquals(esperado, assertThrows(ApiException.class, accion).getStatus());
    }

    @Test
    void soloLoGestionanSuUsuarioYElAdministrador() {
        falla(HttpStatus.FORBIDDEN, () -> servicio.modificar(1, datos(10), OTRO));
        falla(HttpStatus.FORBIDDEN, () -> servicio.borrar(1, OTRO));
        assertEquals(10, servicio.modificar(1, datos(10), GESTOR).capacidadMax());
        assertEquals(20, servicio.modificar(1, datos(20), ADMIN).capacidadMax());
    }

    @Test
    void sinVerificarSoloLoVenSuGestorYElAdministrador() {
        falla(HttpStatus.NOT_FOUND, () -> servicio.obtener(1, null));
        falla(HttpStatus.NOT_FOUND, () -> servicio.obtener(1, OTRO));
        falla(HttpStatus.UNAUTHORIZED, () -> servicio.listar(false, null));
        falla(HttpStatus.FORBIDDEN, () -> servicio.listar(false, OTRO));
        assertEquals(1, servicio.obtener(1, GESTOR).id());
        assertEquals(1, servicio.obtener(1, ADMIN).id());
    }

    @Test
    void alVerificarElGestorPasaATenerRolRefugio() {
        Usuario gestor = new Usuario();
        when(usuarios.findById(GESTOR.id())).thenReturn(Optional.of(gestor));
        assertTrue(servicio.verificar(1).verificado());
        assertEquals(Rol.REFUGIO, gestor.getRol());
    }

    @Test
    void noSeBorraConAnimalesNiConReportesAbiertos() {
        when(refugios.tieneAnimales(1)).thenReturn(true, false);
        when(reportes.existsByRefugioIdAndEstadoIn(eq(1), anyCollection())).thenReturn(true);
        falla(HttpStatus.CONFLICT, () -> servicio.borrar(1, ADMIN));
        falla(HttpStatus.CONFLICT, () -> servicio.borrar(1, ADMIN));
        verify(refugios, never()).delete(any(Refugio.class));
    }

    @Test
    void conflictosAlCrearYModificar() {
        when(refugios.contarPlazasOcupadas(1)).thenReturn(8L);
        falla(HttpStatus.CONFLICT, () -> servicio.modificar(1, datos(7), GESTOR));

        when(refugios.existsByIdUsuario(GESTOR.id())).thenReturn(true);
        falla(HttpStatus.CONFLICT, () -> servicio.crear(datos(10), GESTOR));

        when(refugios.findByCif("B12345678")).thenReturn(Optional.of(refugio));
        falla(HttpStatus.CONFLICT, () -> servicio.crear(datos(10), OTRO));
    }
}

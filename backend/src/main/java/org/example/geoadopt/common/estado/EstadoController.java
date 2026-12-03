package org.example.geoadopt.common.estado;

import java.sql.Connection;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/estado
 *
 * Ruta pública para comprobar que el servidor está funcionando.
 * Indica además si hay conexión con PostgreSQL, sin hacer fallar la
 * respuesta cuando la base de datos no está disponible.
 */
@RestController
@RequestMapping("/api")
public class EstadoController {

    private final DataSource dataSource;

    public EstadoController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("ok", true);
        respuesta.put("servicio", "geoadopt-api");
        respuesta.put("baseDatos", comprobarBaseDatos());
        respuesta.put("fecha", OffsetDateTime.now().toString());
        return respuesta;
    }

    private String comprobarBaseDatos() {
        try (Connection conexion = dataSource.getConnection()) {
            return conexion.isValid(2) ? "conectada" : "sin conexión";
        } catch (Exception e) {
            return "sin conexión";
        }
    }
}

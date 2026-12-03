package org.example.geoadopt.common.estado;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Prueba de GET /api/estado sin necesitar PostgreSQL encendido.
 */
class EstadoControllerTest {

    @Test
    void responde200ConOkTrueAunqueNoHayaBaseDatos() throws Exception {
        DataSource sinConexion = mock(DataSource.class);
        when(sinConexion.getConnection()).thenThrow(new SQLException("sin BD"));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new EstadoController(sinConexion)).build();

        mvc.perform(get("/api/estado"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ok").value(true))
            .andExpect(jsonPath("$.baseDatos").value("sin conexión"));
    }
}

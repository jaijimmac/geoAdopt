package org.example.geoadopt;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:geoadopt;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1;"
                + "INIT=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP WITH TIME ZONE",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@Sql(scripts = {"file:../database/schema.sql", "file:../database/datos_prueba.sql"},
        config = @SqlConfig(encoding = "UTF-8"))
class ApiIntegracionTest {
    private static final String REFUGIO_NUEVO = """
            {"nombre":"Refugio Norte","cif":"b99999999","direccion":"Calle 1, Sevilla",
             "latitud":37.4,"longitud":-5.9,"capacidadMax":10}""";
    private static final String REPORTE_NUEVO = """
            {"idUsuario":2,"especie":"Perro","latitud":37.3891,"longitud":-5.9845,"fotos":["https://x/1.jpg"]}""";

    @Autowired private WebApplicationContext contexto;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private ResultActions pedir(HttpMethod metodo, String ruta, String token, String json) throws Exception {
        MockHttpServletRequestBuilder peticion = request(metodo, ruta);
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(peticion);
    }

    private ResultActions ver(String ruta, String token) throws Exception {
        return pedir(HttpMethod.GET, ruta, token, null);
    }

    private String entrar(String email) throws Exception {
        String respuesta = pedir(HttpMethod.POST, "/api/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"Geoadopt123\"}")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    @Test
    void cadaRolVeSusReportesConElNombreDelRefugio() throws Exception {
        String carlos = entrar("carlos@gmail.com");
        ver("/api/reportes", carlos).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(1, 3, 5)))
                .andExpect(jsonPath("$[0].nombreRefugio").doesNotExist())
                .andExpect(jsonPath("$[1].nombreRefugio").value("Refugio Huellas"))
                .andExpect(jsonPath("$[1].fotos", hasSize(1)));
        ver("/api/reportes?estado=enviado", carlos).andExpect(jsonPath("$[*].id", contains(1)));
        ver("/api/reportes", entrar("patitas@gmail.com")).andExpect(jsonPath("$[*].id", contains(2, 8, 9)));
        ver("/api/reportes", entrar("admin@geoadopt.es")).andExpect(jsonPath("$", hasSize(9)));
    }

    @Test
    void rutasCombinadasYSusPermisos() throws Exception {
        String carlos = entrar("carlos@gmail.com");
        String admin = entrar("admin@geoadopt.es");
        ver("/api/usuarios/1/reportes", null).andExpect(status().isUnauthorized());
        ver("/api/usuarios/1/reportes", carlos).andExpect(jsonPath("$", hasSize(3)));
        ver("/api/usuarios/2/reportes", carlos).andExpect(status().isForbidden());
        ver("/api/usuarios/2/reportes", admin).andExpect(jsonPath("$", hasSize(2)));
        ver("/api/usuarios/999/reportes", admin).andExpect(status().isNotFound());
        ver("/api/refugios/1/reportes?estado=asignado", entrar("patitas@gmail.com"))
                .andExpect(jsonPath("$[*].id", contains(8)));
        ver("/api/refugios/1/reportes", carlos).andExpect(status().isForbidden());
    }

    @Test
    void elReporteNuevoEsDelUsuarioDelTokenYSeAsignaAlMasCercano() throws Exception {
        pedir(HttpMethod.POST, "/api/reportes", null, REPORTE_NUEVO).andExpect(status().isUnauthorized());
        pedir(HttpMethod.POST, "/api/reportes", entrar("pedro@gmail.com"), REPORTE_NUEVO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(9))
                .andExpect(jsonPath("$.nombreRefugio").value("Refugio Patitas"));
        pedir(HttpMethod.POST, "/api/reportes", entrar("ana@gmail.com"), REPORTE_NUEVO)
                .andExpect(status().isConflict());
        pedir(HttpMethod.DELETE, "/api/reportes/1", entrar("laura@gmail.com"), null)
                .andExpect(status().isForbidden());
    }

    @Test
    void elPublicoSoloVeRefugiosVerificados() throws Exception {
        ver("/api/refugios", null).andExpect(jsonPath("$[*].id", contains(1, 2, 3, 4)));
        ver("/api/refugios/1", null).andExpect(status().isOk());
        ver("/api/refugios/5", null).andExpect(status().isNotFound());
        ver("/api/refugios/abc", null).andExpect(status().isBadRequest());
        ver("/api/refugios?verificado=false", null).andExpect(status().isUnauthorized());
        ver("/api/refugios?verificado=false", entrar("admin@geoadopt.es"))
                .andExpect(jsonPath("$[*].id", contains(5)));
    }

    @Test
    void cicloCompletoDeUnRefugio() throws Exception {
        String carlos = entrar("carlos@gmail.com");
        String admin = entrar("admin@geoadopt.es");
        pedir(HttpMethod.POST, "/api/refugios", admin, REFUGIO_NUEVO).andExpect(status().isForbidden());
        pedir(HttpMethod.POST, "/api/refugios", carlos, REFUGIO_NUEVO).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.cif").value("B99999999"))
                .andExpect(jsonPath("$.verificado").value(false));
        pedir(HttpMethod.POST, "/api/refugios", carlos, REFUGIO_NUEVO).andExpect(status().isConflict());
        pedir(HttpMethod.PATCH, "/api/refugios/6/verificar", carlos, null).andExpect(status().isForbidden());
        pedir(HttpMethod.PATCH, "/api/refugios/6/verificar", admin, null).andExpect(status().isOk());
        ver("/api/auth/yo", carlos).andExpect(jsonPath("$.rol").value("refugio"));
        pedir(HttpMethod.PUT, "/api/refugios/6", carlos, REFUGIO_NUEVO.replace("Norte", "Sur"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Refugio Sur"));
        pedir(HttpMethod.DELETE, "/api/refugios/1", carlos, null).andExpect(status().isForbidden());
        pedir(HttpMethod.DELETE, "/api/refugios/1", admin, null).andExpect(status().isConflict());
        pedir(HttpMethod.DELETE, "/api/refugios/6", carlos, null).andExpect(status().isOk());
        ver("/api/refugios/6", admin).andExpect(status().isNotFound());
        ver("/api/auth/yo", carlos).andExpect(jsonPath("$.rol").value("usuario"));
    }

    @Test
    void registroYLoginConLaCuentaNueva() throws Exception {
        String cuenta = """
                {"nombre":"Eva","email":"Eva@gmail.com","password":"Geoadopt123","aceptaPrivacidad":true}""";
        pedir(HttpMethod.POST, "/api/auth/registro", null, cuenta).andExpect(status().isCreated());
        pedir(HttpMethod.POST, "/api/auth/registro", null, cuenta).andExpect(status().isConflict());
        ver("/api/auth/yo", entrar("eva@gmail.com")).andExpect(jsonPath("$.email").value("eva@gmail.com"));
        ver("/api/auth/yo", null).andExpect(status().isUnauthorized());
    }
}

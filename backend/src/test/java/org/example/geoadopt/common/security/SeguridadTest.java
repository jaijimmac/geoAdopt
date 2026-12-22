package org.example.geoadopt.common.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.example.geoadopt.shelter.repository.RefugioRepository;
import org.example.geoadopt.user.entity.Rol;
import org.example.geoadopt.user.entity.Usuario;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SeguridadTest {
    @Autowired private WebApplicationContext contexto;
    @Autowired private TokenService tokens;
    @Autowired private JwtEncoder codificador;
    @Autowired private PasswordEncoder passwords;
    @MockitoBean private UsuarioRepository usuarios;
    @MockitoBean private RefugioRepository refugios;
    @MockitoBean private PlatformTransactionManager transacciones;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private Usuario usuario(Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNombre("Carlos");
        usuario.setEmail("carlos@gmail.com");
        usuario.setPasswordHash(passwords.encode("Geoadopt123"));
        usuario.setRol(rol);
        return usuario;
    }

    private ResultActions enviar(String ruta, String json) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/reportes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Debes iniciar sesión"));
    }

    @Test
    void tokenFalsoOCaducadoDevuelve401() throws Exception {
        Instant hace3Horas = Instant.now().minus(Duration.ofHours(3));
        String caducado = codificador.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().subject("1").claim("rol", "ADMIN")
                        .issuedAt(hace3Horas).expiresAt(hace3Horas.plus(Duration.ofHours(2))).build()))
                .getTokenValue();
        for (String token : new String[] {"esto.no.vale", caducado}) {
            mvc.perform(get("/api/reportes").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("Sesión caducada o token no válido"));
        }
    }

    @Test
    void soloElAdministradorVerificaRefugios() throws Exception {
        mvc.perform(patch("/api/refugios/5/verificar")
                        .header("Authorization", "Bearer " + tokens.generar(usuario(Rol.USUARIO))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("No tienes permiso"));

        mvc.perform(patch("/api/refugios/5/verificar")
                        .header("Authorization", "Bearer " + tokens.generar(usuario(Rol.ADMIN))))
                .andExpect(status().isNotFound());
    }

    @Test
    void loginCorrectoDevuelveTokenSinLaPassword() throws Exception {
        when(usuarios.findByEmail("carlos@gmail.com")).thenReturn(Optional.of(usuario(Rol.USUARIO)));
        enviar("/api/auth/login", "{\"email\":\" Carlos@Gmail.com \",\"password\":\"Geoadopt123\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("usuario"))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void loginIncorrectoDevuelveElMismo401EnLosDosCasos() throws Exception {
        when(usuarios.findByEmail("carlos@gmail.com")).thenReturn(Optional.of(usuario(Rol.USUARIO)));
        for (String email : new String[] {"carlos@gmail.com", "nadie@gmail.com"}) {
            enviar("/api/auth/login", "{\"email\":\"" + email + "\",\"password\":\"incorrecta\"}")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
        }
    }

    @Test
    void registroGuardaLaPasswordCifradaYNoDejaElegirRol() throws Exception {
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        enviar("/api/auth/registro", """
                {"nombre":"Eva","email":"eva@gmail.com","password":"Secreta123","aceptaPrivacidad":true,"rol":"ADMIN"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("usuario"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(guardado.capture());
        assertNotEquals("Secreta123", guardado.getValue().getPasswordHash());
        assertTrue(passwords.matches("Secreta123", guardado.getValue().getPasswordHash()));
    }

    @Test
    void registroConEmailRepetido409YDatosIncompletos400() throws Exception {
        when(usuarios.existsByEmail("carlos@gmail.com")).thenReturn(true);
        enviar("/api/auth/registro", """
                {"nombre":"Eva","email":"carlos@gmail.com","password":"Secreta123","aceptaPrivacidad":true}""")
                .andExpect(status().isConflict());
        enviar("/api/auth/registro", "{\"nombre\":\"Eva\",\"email\":\"eva\",\"password\":\"corta\"}")
                .andExpect(status().isBadRequest());
        verify(usuarios, never()).save(any());
    }
}

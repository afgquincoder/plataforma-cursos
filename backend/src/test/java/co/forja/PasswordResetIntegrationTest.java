package co.forja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import co.forja.auth.AuthCookies;
import co.forja.auth.TokenService;
import co.forja.mail.Mailer;
import co.forja.shared.ForjaProperties;
import co.forja.user.AppUserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordResetIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    AppUserRepository users;

    @Autowired
    ForjaProperties properties;

    @Autowired
    JdbcClient jdbc;

    @MockitoBean
    Mailer mailer;

    String email;

    @BeforeEach
    void crearCuenta() throws Exception {
        when(mailer.enabled()).thenReturn(true);
        email = "olvido" + System.nanoTime() + "@prueba.co";
        postJson("/api/auth/register", "{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"clave-vieja\"}".formatted(email))
                .andExpect(status().isCreated());
    }

    @Test
    void cambiaLaContrasenaYCierraLasSesionesAnteriores() throws Exception {
        Instant ayer = Instant.now().minus(Duration.ofDays(1));
        Cookie vieja = new Cookie(AuthCookies.NAME, new TokenService(properties, Clock.fixed(ayer, ZoneOffset.UTC))
                .issue(users.findByEmailIgnoreCase(email).orElseThrow()));
        mvc.perform(get("/api/auth/me").cookie(vieja)).andExpect(status().isOk());

        String code = pedirCodigo();
        Cookie nueva = cambiar(code, "clave-nueva").andExpect(status().isOk()).andReturn().getResponse().getCookie(AuthCookies.NAME);

        mvc.perform(get("/api/auth/me").cookie(nueva)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").cookie(vieja)).andExpect(status().isUnauthorized());
        ingresar("clave-vieja").andExpect(status().isUnauthorized());
        ingresar("clave-nueva").andExpect(status().isOk());
        // El código sirve una sola vez.
        cambiar(code, "otra-clave-mas").andExpect(status().isBadRequest());
    }

    @Test
    void trasCincoIntentosElCodigoCorrectoYaNoSirve() throws Exception {
        String code = pedirCodigo();
        String malo = code.equals("000000") ? "000001" : "000000";
        for (int i = 0; i < 5; i++) {
            cambiar(malo, "clave-nueva").andExpect(status().isBadRequest());
        }
        cambiar(code, "clave-nueva").andExpect(status().isBadRequest());
        ingresar("clave-vieja").andExpect(status().isOk());
    }

    @Test
    void elCodigoVence() throws Exception {
        String code = pedirCodigo();
        jdbc.sql("UPDATE password_reset SET expires_at = now() - interval '1 minute' WHERE user_id = :id")
                .param("id", users.findByEmailIgnoreCase(email).orElseThrow().getId()).update();
        cambiar(code, "clave-nueva").andExpect(status().isBadRequest());
    }

    @Test
    void noRevelaSiElCorreoExisteYLimitaLosEnvios() throws Exception {
        String desconocido = "nadie" + System.nanoTime() + "@prueba.co";
        for (int i = 0; i < 3; i++) {
            olvide(desconocido).andExpect(status().isAccepted());
        }
        olvide(desconocido).andExpect(status().isTooManyRequests());
        Thread.sleep(300); // el envío ocurre en segundo plano
        verify(mailer, never()).send(eq(desconocido), any(), any());
    }

    @Test
    void avisaSiElCorreoNoEstaConfigurado() throws Exception {
        when(mailer.enabled()).thenReturn(false);
        olvide(email).andExpect(status().isServiceUnavailable());
    }

    private String pedirCodigo() throws Exception {
        olvide(email).andExpect(status().isAccepted());
        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(mailer, timeout(5000)).send(eq(email), any(), text.capture());
        Matcher m = Pattern.compile("\\b\\d{6}\\b").matcher(text.getValue());
        assertThat(m.find()).isTrue();
        return m.group();
    }

    private ResultActions olvide(String correo) throws Exception {
        return postJson("/api/auth/password/forgot", "{\"email\":\"%s\"}".formatted(correo));
    }

    private ResultActions cambiar(String code, String password) throws Exception {
        return postJson("/api/auth/password/reset",
                "{\"email\":\"%s\",\"code\":\"%s\",\"password\":\"%s\"}".formatted(email, code, password));
    }

    private ResultActions ingresar(String password) throws Exception {
        return postJson("/api/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}

package co.forja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import co.forja.auth.AuthCookies;
import co.forja.auth.TokenService;
import co.forja.catalog.LessonRepository;
import co.forja.shared.ForjaProperties;
import co.forja.user.AppUser;
import co.forja.user.AppUserRepository;

/**
 * Prueba de punta a punta contra PostgreSQL real (local o el servicio de CI).
 * Registra un usuario, abre una lección, responde un quiz y verifica puntos y racha.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    LessonRepository lessons;

    @Autowired
    AppUserRepository users;

    @Autowired
    ForjaProperties properties;

    @Test
    void laDocumentacionDeLaApiEstaCerradaPorDefecto() throws Exception {
        mvc.perform(get("/api/docs")).andExpect(status().isNotFound());
        mvc.perform(get("/api/docs/ui")).andExpect(status().isNotFound());
    }

    @Test
    void flujoCompletoDeEstudiante() throws Exception {
        String email = "estudiante" + System.nanoTime() + "@prueba.co";
        Cookie session = mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"" + email + "\",\"password\":\"clave-segura\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getCookie(AuthCookies.NAME);
        assertThat(session).isNotNull();
        assertThat(session.isHttpOnly()).isTrue();

        mvc.perform(get("/api/courses").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("como-aprender"));

        mvc.perform(get("/api/courses/como-aprender/lessons/bienvenida").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocks[1].type").value("quiz"))
                .andExpect(jsonPath("$.blocks[1].questions[0].answer").doesNotExist());

        long lessonId = lessons.findAll().stream().filter(l -> l.getSlug().equals("bienvenida")).findFirst().orElseThrow().getId();
        mvc.perform(post("/api/lessons/{id}/activities/quiz-bienvenida/quiz", lessonId).with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"answers\":[1,1,2]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.pointsEarned").value(10));

        // Aprobar de nuevo no vuelve a dar puntos
        mvc.perform(post("/api/lessons/{id}/activities/quiz-bienvenida/quiz", lessonId).with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"answers\":[1,1,2]}"))
                .andExpect(jsonPath("$.pointsEarned").value(0));

        mvc.perform(get("/api/me/stats").cookie(session))
                .andExpect(jsonPath("$.points").value(10))
                .andExpect(jsonPath("$.currentStreak").value(1));
    }

    @Test
    void laEvaluacionConIaCorreEnSegundoPlano() throws Exception {
        String email = "async" + System.nanoTime() + "@prueba.co";
        Cookie session = mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Leo\",\"email\":\"" + email + "\",\"password\":\"clave-segura\"}"))
                .andReturn().getResponse().getCookie(AuthCookies.NAME);
        long lessonId = lessons.findAll().stream().filter(l -> l.getSlug().equals("bienvenida")).findFirst().orElseThrow().getId();

        String body = mvc.perform(post("/api/lessons/{id}/activities/caso-metas/evaluate", lessonId).with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"answer\":\"Quiero aprender\"}"))
                .andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();
        String jobId = body.replaceAll(".*\"jobId\":\"([^\"]+)\".*", "$1");

        // En pruebas no hay GEMINI_API_KEY: el trabajo termina en FAILED con un mensaje claro.
        String status = "PENDING";
        for (int i = 0; i < 50 && status.equals("PENDING"); i++) {
            Thread.sleep(100);
            String json = mvc.perform(get("/api/evaluations/{id}", jobId).cookie(session))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            status = json.replaceAll(".*\"status\":\"([A-Z]+)\".*", "$1");
        }
        assertThat(status).isEqualTo("FAILED");

        // Una actividad inexistente se rechaza al instante, sin encolar nada.
        mvc.perform(post("/api/lessons/{id}/activities/no-existe/evaluate", lessonId).with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"answer\":\"x\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaPeticionesSinSesionOSinCsrf() throws Exception {
        mvc.perform(get("/api/courses")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@b.co\",\"password\":\"x\"}")).andExpect(status().isForbidden());
    }

    @Test
    void laSesionDuraMesesYPideLaContrasenaCada72Horas() throws Exception {
        String email = "sesion" + System.nanoTime() + "@prueba.co";
        Cookie session = mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sol\",\"email\":\"" + email + "\",\"password\":\"clave-segura\"}"))
                .andExpect(jsonPath("$.passwordDueAt").exists())
                .andReturn().getResponse().getCookie(AuthCookies.NAME);
        assertThat(session.getMaxAge()).isEqualTo((int) Duration.ofDays(180).toSeconds());

        AppUser user = users.findByEmailIgnoreCase(email).orElseThrow();
        Instant hace100Dias = Instant.now().minus(Duration.ofDays(100)).truncatedTo(ChronoUnit.SECONDS);
        String viejo = new TokenService(properties, Clock.fixed(hace100Dias, ZoneOffset.UTC)).issue(user);

        // La sesión sigue viva: solo informa que ya toca escribir la contraseña.
        mvc.perform(get("/api/auth/me").cookie(new Cookie(AuthCookies.NAME, viejo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwordDueAt").value(hace100Dias.plus(Duration.ofHours(72)).toString()));
    }

    @Test
    void validaElRegistro() throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"no-es-correo\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }
}

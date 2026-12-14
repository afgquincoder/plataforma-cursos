package co.forja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import co.forja.auth.AuthCookies;
import co.forja.catalog.LessonRepository;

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
    void rechazaPeticionesSinSesionOSinCsrf() throws Exception {
        mvc.perform(get("/api/courses")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@b.co\",\"password\":\"x\"}")).andExpect(status().isForbidden());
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

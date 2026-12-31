package co.forja.assistant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import co.forja.auth.AuthCookies;
import co.forja.catalog.Course;
import co.forja.catalog.CourseRepository;
import co.forja.catalog.Lesson;
import co.forja.catalog.LessonRepository;
import co.forja.evaluation.AiModel;
import co.forja.evaluation.AiPrompt;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** El asistente con contenido y base de datos reales; solo la IA es simulada. */
@SpringBootTest
@AutoConfigureMockMvc
class AssistantIntegrationTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    CourseRepository courses;
    @Autowired
    LessonRepository lessons;
    @Autowired
    JsonMapper mapper;
    @MockitoBean
    AiModel model;

    private Cookie session;

    @BeforeEach
    void register() throws Exception {
        session = mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"dudas" + System.nanoTime() + "@prueba.co\",\"password\":\"clave-segura\"}"))
                .andReturn().getResponse().getCookie(AuthCookies.NAME);
    }

    @Test
    void sabeQueLeccionesYaVioYCualesVienen() throws Exception {
        Lesson variables = lesson("fundamentos-java", "variables-y-tipos");
        Lesson next = after(variables);
        aiAnswers(true, "L:" + variables.getId(), "C:fundamentos-java", "L:" + next.getId(), "L:999999", "C:inventado");

        JsonNode reply = ask("¿Qué es un int?", variables.getId());

        assertThat(reply.at("/answer").asString()).isEqualTo("Respuesta");
        // Se descartan los ids inventados y el curso, que ya está citado por su lección.
        assertThat(reply.at("/references")).hasSize(2);
        assertThat(reply.at("/references/0/relation").asString()).isEqualTo("SEEN");
        assertThat(reply.at("/references/0/lessonSlug").asString()).isEqualTo(variables.getSlug());
        assertThat(reply.at("/references/1/relation").asString()).isEqualTo("AHEAD");

        String system = prompt().system();
        assertThat(system)
                .contains("LECCIÓN ABIERTA · la lección " + variables.getPosition())
                .contains("[L:" + variables.getId() + "] (YA VISTA)")
                .contains("[L:" + next.getId() + "] (MÁS ADELANTE)");
    }

    @Test
    void loQueNoSeEnsenaSeMuestraComoRelacionado() throws Exception {
        Course spring = courses.findBySlug("spring-boot").orElseThrow();
        aiAnswers(false, "C:spring-boot");

        JsonNode reply = ask("¿Qué es Kafka?", null);

        assertThat(reply.at("/references/0/relation").asString()).isEqualTo("RELATED");
        assertThat(reply.at("/references/0/phase").asString()).isEqualTo(spring.getPhase());
        assertThat(reply.at("/references/0/available").asBoolean()).isEqualTo(spring.isAvailable());
        assertThat(prompt().system()).contains("Todavía no ha empezado ninguna lección.");
    }

    @Test
    void recuerdaElAvanceAunqueNoHayaLeccionAbiertaYNuncaFiltraRespuestas() throws Exception {
        Lesson welcome = lesson("como-aprender", "bienvenida");
        mvc.perform(post("/api/lessons/{id}/activities/quiz-bienvenida/quiz", welcome.getId()).with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content("{\"answers\":[1,1,2]}")).andExpect(status().isOk());
        aiAnswers(true);

        ask("No entendí la bienvenida de Forja", null);

        String system = prompt().system();
        assertThat(system).contains("[L:" + welcome.getId() + "] (YA VISTA)").contains("[ACTIVIDAD YA APROBADA] Quiz")
                .doesNotContain("rubric");
        String explanation = mapper.readTree(welcome.getBlocksJson()).at("/1/questions/0/explanation").asString();
        assertThat(explanation).isNotBlank();
        assertThat(system).doesNotContain(explanation);
    }

    @Test
    void enviaLaConversacionAnterior() throws Exception {
        aiAnswers(true);
        ask(Map.of("question", "¿Y para qué sirve?", "history", List.of(
                Map.of("fromStudent", true, "text", "¿Qué es Docker?"),
                Map.of("fromStudent", false, "text", "Es una herramienta de contenedores."))));

        assertThat(prompt().turns()).extracting(AiPrompt.Turn::role).containsExactly("user", "model", "user");
    }

    @Test
    void validaYExigeSesion() throws Exception {
        mvc.perform(post("/api/assistant/questions").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"  \"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.question").exists());
        mvc.perform(post("/api/assistant/questions").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"hola\"}")).andExpect(status().isUnauthorized());
    }

    private void aiAnswers(boolean taughtInRoute, String... references) {
        when(model.generateJson(any())).thenReturn(mapper.valueToTree(
                Map.of("answer", "Respuesta", "taughtInRoute", taughtInRoute, "references", List.of(references))));
    }

    private AiPrompt prompt() {
        ArgumentCaptor<AiPrompt> captor = ArgumentCaptor.forClass(AiPrompt.class);
        verify(model).generateJson(captor.capture());
        return captor.getValue();
    }

    private JsonNode ask(String question, Long lessonId) throws Exception {
        return ask(lessonId == null ? Map.of("question", question) : Map.of("question", question, "lessonId", lessonId));
    }

    private JsonNode ask(Map<String, Object> body) throws Exception {
        String accepted = mvc.perform(post("/api/assistant/questions").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body)))
                .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString();
        String jobId = mapper.readTree(accepted).path("jobId").asString();
        for (int i = 0; i < 100; i++) {
            JsonNode job = mapper.readTree(mvc.perform(get("/api/evaluations/{id}", jobId).cookie(session))
                    .andReturn().getResponse().getContentAsString());
            if (!job.path("status").asString().equals("PENDING")) {
                assertThat(job.path("status").asString()).as(job.toString()).isEqualTo("DONE");
                return job.path("result");
            }
            Thread.sleep(50);
        }
        throw new AssertionError("El asistente no respondió");
    }

    private Lesson lesson(String course, String slug) {
        return lessons.findByCourseAndSlug(courses.findBySlug(course).orElseThrow(), slug).orElseThrow();
    }

    private Lesson after(Lesson lesson) {
        return lessons.findByCourseOrderByPositionAsc(lesson.getCourse()).get(lesson.getPosition());
    }
}

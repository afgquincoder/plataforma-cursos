package co.forja.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import co.forja.projects.ProjectCatalog;
import tools.jackson.databind.json.JsonMapper;

/** Valida todo el contenido del repositorio: si una lección o proyecto está mal escrito, el build falla. */
class ContentValidationTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void todasLasLeccionesSonValidas() throws Exception {
        LessonParser parser = new LessonParser(mapper);
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath*:content/cursos/*/*.md");
        assertThat(files).isNotEmpty();
        for (Resource file : files) {
            var lesson = parser.parse(file.getContentAsString(StandardCharsets.UTF_8), file.getFilename());
            assertThat(lesson.blocks()).as(file.getFilename()).isNotEmpty();
            lesson.blocks().stream().filter(Block::isActivity).forEach(b ->
                    assertThat(b.forStudent()).as("actividad %s en %s", b.id(), file.getFilename()).isNotNull());
        }
    }

    @Test
    void losProyectosSonValidos() {
        var catalog = new ProjectCatalog(mapper);
        assertThat(catalog.all()).hasSize(3);
        catalog.all().forEach(p -> {
            assertThat(p.milestones()).as(p.slug()).isNotEmpty();
            p.milestones().forEach(m -> assertThat(m.rubric()).as(m.id()).isNotBlank());
        });
    }
}

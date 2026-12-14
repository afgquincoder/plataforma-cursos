package co.forja.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class LessonParserTest {

    private final LessonParser parser = new LessonParser(JsonMapper.builder().build());

    @Test
    void separaTeoriaYActividades() {
        String source = """
                ---
                slug: prueba
                title: "Lección de prueba"
                minutes: 12
                ---
                # Título

                Texto con código normal:

                ```java
                System.out.println("hola");
                ```

                ```quiz
                id: q1
                questions:
                  - prompt: "¿2 + 2?"
                    options: ["3", "4"]
                    answer: 1
                    explanation: "Suma básica"
                ```

                Más teoría.

                ```caso
                id: c1
                prompt: "Explica algo"
                rubric: "secreta"
                ```
                """;

        var lesson = parser.parse(source, "prueba.md");

        assertThat(lesson.slug()).isEqualTo("prueba");
        assertThat(lesson.minutes()).isEqualTo(12);
        assertThat(lesson.blocks()).hasSize(4);
        assertThat(lesson.blocks().get(0)).isInstanceOf(Block.Markdown.class);
        assertThat(((Block.Markdown) lesson.blocks().get(0)).content()).contains("```java");
        assertThat(lesson.blocks().get(1)).isInstanceOf(Block.Quiz.class);
        assertThat(lesson.blocks().get(3)).isInstanceOf(Block.OpenCase.class);
    }

    @Test
    void laVersionParaEstudianteOcultaRespuestasYRubricas() {
        var quiz = new Block.Quiz("q", "t", 10, java.util.List.of(new Block.Question("p", java.util.List.of("a", "b"), 1, "e")));
        var hidden = (Block.Quiz) quiz.forStudent();
        assertThat(hidden.questions().getFirst().answer()).isNull();
        assertThat(hidden.questions().getFirst().explanation()).isNull();

        var caso = new Block.OpenCase("c", "t", 20, "p", 50, "rubrica secreta");
        assertThat(((Block.OpenCase) caso.forStudent()).rubric()).isNull();
    }

    @Test
    void rechazaRespuestasFueraDeRango() {
        String source = """
                ---
                slug: x
                title: x
                ---
                ```quiz
                id: q1
                questions:
                  - prompt: "?"
                    options: ["a"]
                    answer: 3
                ```
                """;
        assertThatThrownBy(() -> parser.parse(source, "x.md")).hasMessageContaining("respuesta inválida");
    }
}

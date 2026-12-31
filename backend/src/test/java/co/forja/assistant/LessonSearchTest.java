package co.forja.assistant;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class LessonSearchTest {

    private final List<String> texts = List.of(
            "Una variable guarda un dato para usarlo en el código",
            "Los métodos agrupan código para reutilizarlo. Un método recibe parámetros",
            "Un ciclo repite código para cada dato");

    @Test
    void ignoraTildesPluralesYPalabrasComunes() {
        assertThat(LessonSearch.rank(texts, "¿Para qué sirve un METODO?")).startsWith(1);
        assertThat(LessonSearch.rank(texts, "ciclos")).containsExactly(2);
    }

    @Test
    void sinCoincidenciasNoDevuelveNada() {
        assertThat(LessonSearch.rank(texts, "kubernetes")).isEmpty();
        assertThat(LessonSearch.rank(List.of(), "ciclos")).isEmpty();
    }
}

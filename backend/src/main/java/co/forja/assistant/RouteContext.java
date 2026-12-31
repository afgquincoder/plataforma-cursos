package co.forja.assistant;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import co.forja.assistant.AssistantDtos.Reference;
import co.forja.assistant.AssistantDtos.Relation;

/**
 * Lo que la IA necesita saber para responder, y los lugares de la ruta que puede citar.
 *
 * @param map      índice de la ruta completa, con ids citables
 * @param position frase que describe en qué punto va el estudiante
 * @param lessons  texto de las lecciones útiles para esta pregunta
 * @param places   lugares citables por id; la relación indica si el estudiante ya llegó a ellos
 */
record RouteContext(String map, String position, String lessons, Map<String, Reference> places) {

    private static final int MAX_REFERENCES = 3;

    /** Traduce los ids que citó la IA. Los inventados se descartan: nunca se muestra un lugar que no existe. */
    List<Reference> resolve(List<String> ids, boolean taughtInRoute) {
        List<Reference> found = ids.stream().map(String::strip).distinct().map(places::get).filter(Objects::nonNull).toList();
        return found.stream()
                // Si ya se cita una lección, repetir su curso no aporta.
                .filter(r -> r.lessonSlug() != null || found.stream()
                        .noneMatch(o -> o.lessonSlug() != null && o.courseSlug().equals(r.courseSlug())))
                .limit(MAX_REFERENCES)
                .map(r -> taughtInRoute ? r : new Reference(Relation.RELATED, r.phase(), r.courseSlug(), r.courseTitle(),
                        r.available(), r.lessonSlug(), r.lessonTitle(), r.lessonPosition()))
                .toList();
    }

}

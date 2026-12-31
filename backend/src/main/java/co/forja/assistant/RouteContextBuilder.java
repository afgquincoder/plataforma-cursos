package co.forja.assistant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import co.forja.assistant.AssistantDtos.Reference;
import co.forja.assistant.AssistantDtos.Relation;
import co.forja.catalog.Block;
import co.forja.catalog.Course;
import co.forja.catalog.CourseRepository;
import co.forja.catalog.Lesson;
import co.forja.catalog.LessonBlocks;
import co.forja.catalog.LessonRepository;
import co.forja.learning.ProgressRepository;

/**
 * Arma el contexto de una pregunta a partir de la base de datos. Como lee la ruta en cada pregunta, un curso
 * nuevo queda conocido por el asistente apenas se publica, sin configurar nada.
 */
@Component
public class RouteContextBuilder {

    private static final int MAX_SEARCH_RESULTS = 3;

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final LessonBlocks lessonBlocks;
    private final ProgressRepository progress;

    public RouteContextBuilder(CourseRepository courses, LessonRepository lessons, LessonBlocks lessonBlocks,
                               ProgressRepository progress) {
        this.courses = courses;
        this.lessons = lessons;
        this.lessonBlocks = lessonBlocks;
        this.progress = progress;
    }

    @Transactional(readOnly = true)
    public RouteContext build(long userId, Long currentLessonId, String searchText) {
        List<Lesson> all = lessons.findAllByOrderByCourse_PositionAscPositionAsc().stream()
                .filter(l -> l.getCourse().isAvailable()).toList();
        Map<String, ProgressRepository.Progress> saved = progress.findProgressByPrefix(userId, "lesson:");
        int current = indexOf(all, currentLessonId);
        int reached = Math.max(current, furthestWorked(all, userId, saved.keySet()));

        List<List<Block>> blocks = all.stream().map(lessonBlocks::of).toList();
        List<String> texts = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            texts.add(LessonText.full(all.get(i), blocks.get(i), saved));
        }

        Map<String, Reference> places = new HashMap<>();
        String map = map(all, blocks, reached, places);
        return new RouteContext(map, position(all, current, reached), excerpts(all, texts, current, reached, searchText), places);
    }

    /** La lección más avanzada que completó o en la que envió alguna actividad; -1 si no ha empezado. */
    private int furthestWorked(List<Lesson> all, long userId, Set<String> activityRefs) {
        Set<Long> worked = new HashSet<>(progress.completedLessonIds(userId));
        activityRefs.forEach(ref -> worked.add(Long.valueOf(ref.split(":")[1])));
        int furthest = -1;
        for (int i = 0; i < all.size(); i++) {
            if (worked.contains(all.get(i).getId())) {
                furthest = i;
            }
        }
        return furthest;
    }

    private String map(List<Lesson> all, List<List<Block>> blocks, int reached, Map<String, Reference> places) {
        StringBuilder out = new StringBuilder();
        String phase = null;
        for (Course c : courses.findAllByOrderByPositionAsc()) {
            if (!c.getPhase().equals(phase)) {
                phase = c.getPhase();
                out.append("\n## ").append(phase).append('\n');
            }
            List<Integer> own = new ArrayList<>();
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).getCourse().getId().equals(c.getId())) {
                    own.add(i);
                }
            }
            boolean started = !own.isEmpty() && own.getFirst() <= reached;
            String courseId = "C:" + c.getSlug();
            places.put(courseId, new Reference(started ? Relation.SEEN : Relation.AHEAD, c.getPhase(), c.getSlug(),
                    c.getTitle(), c.isAvailable(), null, null, null));
            out.append("- [").append(courseId).append("] Curso \"").append(c.getTitle()).append('"')
                    .append(c.isAvailable() ? "" : " (AÚN NO PUBLICADO: no se conocen sus lecciones)")
                    .append(": ").append(c.getSummary()).append('\n');
            for (int i : own) {
                Lesson l = all.get(i);
                String lessonId = "L:" + l.getId();
                places.put(lessonId, new Reference(i <= reached ? Relation.SEEN : Relation.AHEAD, c.getPhase(), c.getSlug(),
                        c.getTitle(), true, l.getSlug(), l.getTitle(), l.getPosition()));
                out.append("  - [").append(lessonId).append("] ").append(status(i, reached))
                        .append(" Lección ").append(l.getPosition()).append(" \"").append(l.getTitle()).append("\": ")
                        .append(l.getSummary()).append(" Temas: ")
                        .append(String.join("; ", LessonText.headings(blocks.get(i)))).append('\n');
            }
        }
        return out.toString();
    }

    private static String position(List<Lesson> all, int current, int reached) {
        if (reached < 0) {
            return "Todavía no ha empezado ninguna lección.";
        }
        String furthest = "La lección más avanzada a la que ha llegado es " + name(all.get(reached)) + ".";
        return current < 0 ? furthest : "Tiene abierta (o fue la última que abrió) " + name(all.get(current)) + ". " + furthest;
    }

    /** La lección abierta, la anterior a ella y las que más se parecen a la pregunta. */
    private static String excerpts(List<Lesson> all, List<String> texts, int current, int reached, String searchText) {
        Set<Integer> chosen = new LinkedHashSet<>();
        if (current >= 0) {
            chosen.add(current);
        }
        if (current > 0) {
            chosen.add(current - 1);
        }
        int limit = chosen.size() + MAX_SEARCH_RESULTS;
        for (int i : LessonSearch.rank(texts, searchText)) {
            if (chosen.size() == limit) {
                break;
            }
            chosen.add(i);
        }
        return chosen.stream()
                .map(i -> "=== [L:" + all.get(i).getId() + "] " + (i == current ? "LECCIÓN ABIERTA" : status(i, reached))
                        + " · " + name(all.get(i)) + " ===\n" + texts.get(i))
                .collect(Collectors.joining("\n\n"));
    }

    private static String status(int index, int reached) {
        return index <= reached ? "(YA VISTA)" : "(MÁS ADELANTE)";
    }

    private static String name(Lesson l) {
        return "la lección " + l.getPosition() + " \"" + l.getTitle() + "\" del curso \"" + l.getCourse().getTitle() + "\"";
    }

    private static int indexOf(List<Lesson> all, Long lessonId) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(lessonId)) {
                return i;
            }
        }
        return -1;
    }
}

package co.forja.catalog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints públicos (sin sesión) para mostrar la ruta en la página de inicio. */
@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    public record PublicCourse(String slug, String title, String summary, String phase, String icon, boolean available,
                               long lessons) {
    }

    private final CourseRepository courses;
    private final LessonRepository lessons;

    public CatalogController(CourseRepository courses, LessonRepository lessons) {
        this.courses = courses;
        this.lessons = lessons;
    }

    @GetMapping("/route")
    public List<PublicCourse> route() {
        return courses.findAllByOrderByPositionAsc().stream()
                .map(c -> new PublicCourse(c.getSlug(), c.getTitle(), c.getSummary(), c.getPhase(), c.getIcon(),
                        c.isAvailable(), lessons.findByCourseOrderByPositionAsc(c).size()))
                .toList();
    }
}

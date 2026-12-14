package co.forja.catalog;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseOrderByPositionAsc(Course course);

    Optional<Lesson> findByCourseAndSlug(Course course, String slug);

    List<Lesson> findAllByOrderByCourse_PositionAscPositionAsc();
}

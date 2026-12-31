package co.forja.learning;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.forja.auth.CurrentUser;
import co.forja.evaluation.EvaluationController;
import co.forja.evaluation.EvaluationJobs;
import co.forja.learning.LearningDtos.AnswerSubmission;
import co.forja.learning.LearningDtos.CompletionResult;
import co.forja.learning.LearningDtos.CourseDetail;
import co.forja.learning.LearningDtos.CourseSummary;
import co.forja.learning.LearningDtos.LessonDetail;
import co.forja.learning.LearningDtos.QuizSubmission;
import co.forja.learning.LearningDtos.Stats;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class LearningController {

    private final LearningService service;
    private final ProgressRepository progress;
    private final EvaluationJobs jobs;

    public LearningController(LearningService service, ProgressRepository progress, EvaluationJobs jobs) {
        this.service = service;
        this.progress = progress;
        this.jobs = jobs;
    }

    @GetMapping("/courses")
    public List<CourseSummary> route() {
        return service.route(CurrentUser.id());
    }

    @GetMapping("/courses/{slug}")
    public CourseDetail course(@PathVariable String slug) {
        return service.course(CurrentUser.id(), slug);
    }

    @GetMapping("/courses/{courseSlug}/lessons/{lessonSlug}")
    public LessonDetail lesson(@PathVariable String courseSlug, @PathVariable String lessonSlug) {
        return service.lesson(CurrentUser.id(), courseSlug, lessonSlug);
    }

    @PostMapping("/lessons/{lessonId}/activities/{blockId}/quiz")
    public ActivityResult quiz(@PathVariable long lessonId, @PathVariable String blockId,
                               @Valid @RequestBody QuizSubmission body) {
        return service.submitQuiz(CurrentUser.id(), lessonId, blockId, body.answers());
    }

    /** Responde 202 con un id; el resultado se consulta en GET /api/evaluations/{id}. */
    @PostMapping("/lessons/{lessonId}/activities/{blockId}/evaluate")
    public ResponseEntity<EvaluationController.Accepted> evaluate(@PathVariable long lessonId, @PathVariable String blockId,
                                                                  @Valid @RequestBody AnswerSubmission body) {
        long userId = CurrentUser.id();
        service.checkCanEvaluate(userId, lessonId, blockId);
        String jobId = jobs.submit(userId, () -> service.evaluate(userId, lessonId, blockId, body.answer(), body.execution()));
        return ResponseEntity.accepted().body(new EvaluationController.Accepted(jobId));
    }

    @PostMapping("/lessons/{lessonId}/complete")
    public CompletionResult complete(@PathVariable long lessonId) {
        return service.complete(CurrentUser.id(), lessonId);
    }

    @GetMapping("/me/stats")
    public Stats stats() {
        return service.stats(CurrentUser.id());
    }

    @GetMapping("/leaderboard")
    public List<ProgressRepository.LeaderRow> leaderboard() {
        return progress.leaderboard(20);
    }
}

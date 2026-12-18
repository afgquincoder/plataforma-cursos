package co.forja.projects;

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
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    public record StartRequest(
            @Size(max = 300)
            @Pattern(regexp = "^$|^https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/?$",
                    message = "Usa la URL de tu repositorio en GitHub, por ejemplo https://github.com/usuario/proyecto")
            String repoUrl) {
    }

    private final ProjectService service;
    private final EvaluationJobs jobs;

    public ProjectController(ProjectService service, EvaluationJobs jobs) {
        this.service = service;
        this.jobs = jobs;
    }

    @GetMapping
    public List<ProjectService.ProjectSummary> list() {
        return service.list(CurrentUser.id());
    }

    @GetMapping("/{slug}")
    public ProjectService.ProjectDetail detail(@PathVariable String slug) {
        return service.detail(CurrentUser.id(), slug);
    }

    @PostMapping("/{slug}/start")
    public ResponseEntity<Void> start(@PathVariable String slug, @Valid @RequestBody StartRequest body) {
        service.start(CurrentUser.id(), slug, body.repoUrl());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{slug}/milestones/{milestoneId}/evaluate")
    public ResponseEntity<EvaluationController.Accepted> evaluate(@PathVariable String slug, @PathVariable String milestoneId,
                                                                  @Valid @RequestBody AnswerSubmission body) {
        long userId = CurrentUser.id();
        service.checkCanEvaluate(userId, slug, milestoneId);
        String jobId = jobs.submit(userId, () -> service.evaluateMilestone(userId, slug, milestoneId, body.answer()));
        return ResponseEntity.accepted().body(new EvaluationController.Accepted(jobId));
    }
}

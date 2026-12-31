package co.forja.assistant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import co.forja.assistant.AssistantDtos.AskRequest;
import co.forja.auth.CurrentUser;
import co.forja.evaluation.AiUsageLimiter;
import co.forja.evaluation.EvaluationController;
import co.forja.evaluation.EvaluationJobs;
import jakarta.validation.Valid;

@RestController
public class AssistantController {

    private final AssistantService service;
    private final AiUsageLimiter limiter;
    private final EvaluationJobs jobs;

    public AssistantController(AssistantService service, AiUsageLimiter limiter, EvaluationJobs jobs) {
        this.service = service;
        this.limiter = limiter;
        this.jobs = jobs;
    }

    /** Responde 202 con un id; la respuesta se consulta en GET /api/evaluations/{id}. */
    @PostMapping("/api/assistant/questions")
    public ResponseEntity<EvaluationController.Accepted> ask(@Valid @RequestBody AskRequest body) {
        long userId = CurrentUser.id();
        limiter.acquireQuestion(userId);
        String jobId = jobs.submit(userId, () -> service.ask(userId, body));
        return ResponseEntity.accepted().body(new EvaluationController.Accepted(jobId));
    }
}

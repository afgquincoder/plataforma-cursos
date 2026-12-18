package co.forja.evaluation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import co.forja.auth.CurrentUser;

@RestController
public class EvaluationController {

    public record Accepted(String jobId) {
    }

    private final EvaluationJobs jobs;

    public EvaluationController(EvaluationJobs jobs) {
        this.jobs = jobs;
    }

    @GetMapping("/api/evaluations/{jobId}")
    public EvaluationJobs.JobView status(@PathVariable String jobId) {
        return jobs.get(CurrentUser.id(), jobId);
    }
}

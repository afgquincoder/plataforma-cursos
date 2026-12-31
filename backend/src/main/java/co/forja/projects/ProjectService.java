package co.forja.projects;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.forja.evaluation.AiEvaluator;
import co.forja.evaluation.AiFeedback;
import co.forja.evaluation.AiUsageLimiter;
import co.forja.evaluation.EvaluationRequest;
import co.forja.learning.ActivityRecorder;
import co.forja.learning.ActivityResult;
import co.forja.learning.ProgressRepository;
import co.forja.shared.ApiException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProjectService {

    public record MilestoneProgress(boolean passed, int bestScore, int attempts, String lastAnswer, String lastFeedback) {
    }

    public record ProjectSummary(Project project, boolean started, int milestonesPassed) {
    }

    public record ProjectDetail(Project project, boolean started, String repoUrl, Map<String, MilestoneProgress> progress) {
    }

    private final ProjectCatalog catalog;
    private final JdbcClient jdbc;
    private final ProgressRepository progress;
    private final ActivityRecorder recorder;
    private final AiEvaluator evaluator;
    private final AiUsageLimiter limiter;
    private final JsonMapper mapper;

    public ProjectService(ProjectCatalog catalog, JdbcClient jdbc, ProgressRepository progress, ActivityRecorder recorder,
                          AiEvaluator evaluator, AiUsageLimiter limiter, JsonMapper mapper) {
        this.catalog = catalog;
        this.jdbc = jdbc;
        this.progress = progress;
        this.recorder = recorder;
        this.evaluator = evaluator;
        this.limiter = limiter;
        this.mapper = mapper;
    }

    static String ref(String slug, String milestoneId) {
        return "project:" + slug + ":" + milestoneId;
    }

    @Transactional(readOnly = true)
    public List<ProjectSummary> list(long userId) {
        return catalog.all().stream().map(p -> {
            boolean started = repoUrl(userId, p.slug()).isPresent();
            int passed = (int) progress.findProgressByPrefix(userId, "project:" + p.slug() + ":").values().stream()
                    .filter(ProgressRepository.Progress::passed).count();
            return new ProjectSummary(p.forStudent(), started, passed);
        }).toList();
    }

    @Transactional(readOnly = true)
    public ProjectDetail detail(long userId, String slug) {
        Project project = find(slug);
        Optional<String> repo = repoUrl(userId, slug);
        Map<String, ProgressRepository.Progress> saved = progress.findProgressByPrefix(userId, "project:" + slug + ":");
        Map<String, MilestoneProgress> byMilestone = new java.util.HashMap<>();
        for (Project.Milestone m : project.milestones()) {
            ProgressRepository.Progress p = saved.get(ref(slug, m.id()));
            if (p != null) {
                String r = ref(slug, m.id());
                byMilestone.put(m.id(), new MilestoneProgress(p.passed(), p.bestScore(), p.attempts(),
                        progress.lastAnswer(userId, r), progress.lastFeedback(userId, r).orElse(null)));
            }
        }
        return new ProjectDetail(project.forStudent(), repo.isPresent(), repo.filter(s -> !s.isBlank()).orElse(null), byMilestone);
    }

    @Transactional
    public void start(long userId, String slug, String repoUrl) {
        find(slug);
        jdbc.sql("""
                INSERT INTO user_project (user_id, project_slug, repo_url) VALUES (:user, :slug, :repo)
                ON CONFLICT (user_id, project_slug) DO UPDATE SET repo_url = COALESCE(EXCLUDED.repo_url, user_project.repo_url)
                """)
                .param("user", userId).param("slug", slug).param("repo", blankToNull(repoUrl))
                .update();
    }

    /** Validaciones rápidas antes de encolar la evaluación del hito. */
    public void checkCanEvaluate(long userId, String slug, String milestoneId) {
        Project project = find(slug);
        repoUrl(userId, slug).orElseThrow(() -> ApiException.badRequest("Primero elige este proyecto para empezar a trabajar en él."));
        project.milestones().stream().filter(m -> m.id().equals(milestoneId)).findFirst()
                .orElseThrow(() -> ApiException.notFound("No encontramos ese hito."));
        limiter.acquireEvaluation(userId);
    }

    public ActivityResult evaluateMilestone(long userId, String slug, String milestoneId, String answer) {
        Project project = find(slug);
        String repo = repoUrl(userId, slug)
                .orElseThrow(() -> ApiException.badRequest("Primero elige este proyecto para empezar a trabajar en él."));
        Project.Milestone milestone = project.milestones().stream().filter(m -> m.id().equals(milestoneId)).findFirst()
                .orElseThrow(() -> ApiException.notFound("No encontramos ese hito."));
        String reference = "Proyecto: " + project.title() + " (" + String.join(", ", project.stack()) + ")\n"
                + "Repositorio del estudiante: " + (repo.isBlank() ? "(no indicado)" : repo) + "\n"
                + "Entregables del hito:\n- " + String.join("\n- ", milestone.deliverables());
        AiFeedback feedback = evaluator.evaluate(new EvaluationRequest("Hito de proyecto integrador de portafolio",
                milestone.title(), milestone.description(), milestone.rubric(), reference, answer));
        int points = recorder.record(userId, ref(slug, milestoneId), "proyecto", answer, feedback.score(), feedback.passed(),
                mapper.writeValueAsString(feedback), milestone.pointsOrDefault(),
                "Hito aprobado: " + project.title() + " · " + milestone.title());
        return new ActivityResult(feedback.score(), feedback.passed(), points, false, feedback.summary(),
                feedback.strengths(), feedback.improvements(), feedback.nextStep(), null);
    }

    private Optional<String> repoUrl(long userId, String slug) {
        return jdbc.sql("SELECT COALESCE(repo_url, '') FROM user_project WHERE user_id = :user AND project_slug = :slug")
                .param("user", userId).param("slug", slug).query(String.class).optional();
    }

    private Project find(String slug) {
        return catalog.find(slug).orElseThrow(() -> ApiException.notFound("No encontramos ese proyecto."));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

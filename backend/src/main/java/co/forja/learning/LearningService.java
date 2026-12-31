package co.forja.learning;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.forja.catalog.Block;
import co.forja.catalog.Course;
import co.forja.catalog.CourseRepository;
import co.forja.catalog.Lesson;
import co.forja.catalog.LessonBlocks;
import co.forja.catalog.LessonRepository;
import co.forja.evaluation.AiEvaluator;
import co.forja.evaluation.AiFeedback;
import co.forja.evaluation.AiUsageLimiter;
import co.forja.evaluation.EvaluationRequest;
import co.forja.learning.ActivityResult.QuestionResult;
import co.forja.learning.LearningDtos.BlockProgress;
import co.forja.learning.LearningDtos.CompletionResult;
import co.forja.learning.LearningDtos.CourseDetail;
import co.forja.learning.LearningDtos.CourseSummary;
import co.forja.learning.LearningDtos.LessonDetail;
import co.forja.learning.LearningDtos.LessonRef;
import co.forja.learning.LearningDtos.LessonSummary;
import co.forja.learning.LearningDtos.RecentActivity;
import co.forja.learning.LearningDtos.Stats;
import co.forja.shared.ApiException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class LearningService {

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final LessonBlocks lessonBlocks;
    private final ProgressRepository progress;
    private final ActivityRecorder recorder;
    private final AiEvaluator evaluator;
    private final AiUsageLimiter limiter;
    private final JsonMapper mapper;

    public LearningService(CourseRepository courses, LessonRepository lessons, LessonBlocks lessonBlocks,
                           ProgressRepository progress, ActivityRecorder recorder, AiEvaluator evaluator,
                           AiUsageLimiter limiter, JsonMapper mapper) {
        this.courses = courses;
        this.lessons = lessons;
        this.lessonBlocks = lessonBlocks;
        this.progress = progress;
        this.recorder = recorder;
        this.evaluator = evaluator;
        this.limiter = limiter;
        this.mapper = mapper;
    }

    static String ref(long lessonId, String blockId) {
        return "lesson:" + lessonId + ":" + blockId;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<CourseSummary> route(long userId) {
        Set<Long> completed = progress.completedLessonIds(userId);
        return courses.findAllByOrderByPositionAsc().stream().map(c -> summary(c, completed)).toList();
    }

    @Transactional(readOnly = true)
    public CourseDetail course(long userId, String slug) {
        Course course = findCourse(slug);
        Set<Long> completed = progress.completedLessonIds(userId);
        List<LessonSummary> items = lessons.findByCourseOrderByPositionAsc(course).stream()
                .map(l -> new LessonSummary(l.getId(), l.getSlug(), l.getTitle(), l.getSummary(), l.getMinutes(),
                        lessonBlocks.activities(l).size(), completed.contains(l.getId())))
                .toList();
        return new CourseDetail(summary(course, completed), items);
    }

    @Transactional(readOnly = true)
    public LessonDetail lesson(long userId, String courseSlug, String lessonSlug) {
        Course course = findCourse(courseSlug);
        if (!course.isAvailable()) {
            throw ApiException.notFound("Este curso estará disponible pronto.");
        }
        List<Lesson> all = lessons.findByCourseOrderByPositionAsc(course);
        int index = -1;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getSlug().equals(lessonSlug)) {
                index = i;
            }
        }
        if (index < 0) {
            throw ApiException.notFound("No encontramos esa lección.");
        }
        Lesson lesson = all.get(index);
        List<Block> blocks = lessonBlocks.of(lesson);
        Map<String, ProgressRepository.Progress> saved = progress.findProgressByPrefix(userId, "lesson:" + lesson.getId() + ":");
        Map<String, BlockProgress> blockProgress = new HashMap<>();
        for (Block b : blocks) {
            if (!b.isActivity()) {
                continue;
            }
            String ref = ref(lesson.getId(), b.id());
            ProgressRepository.Progress p = saved.get(ref);
            if (p != null) {
                blockProgress.put(b.id(), new BlockProgress(p.passed(), p.bestScore(), p.attempts(),
                        progress.lastAnswer(userId, ref), progress.lastFeedback(userId, ref).orElse(null)));
            }
        }
        LessonRef previous = index > 0 ? lessonRef(all.get(index - 1)) : null;
        LessonRef next = index < all.size() - 1 ? lessonRef(all.get(index + 1)) : nextCourseFirstLesson(course);
        return new LessonDetail(lesson.getId(), lesson.getSlug(), lesson.getTitle(), lesson.getSummary(), lesson.getMinutes(),
                course.getSlug(), course.getTitle(), index + 1, all.size(),
                blocks.stream().map(Block::forStudent).toList(), blockProgress,
                progress.completedLessonIds(userId).contains(lesson.getId()), previous, next);
    }

    @Transactional(readOnly = true)
    public Stats stats(long userId) {
        StreakCalculator.Streak streak = StreakCalculator.calculate(progress.activeDays(userId), recorder.today());
        Set<Long> completed = progress.completedLessonIds(userId);
        List<Lesson> all = lessons.findAllByOrderByCourse_PositionAscPositionAsc().stream()
                .filter(l -> l.getCourse().isAvailable()).toList();
        LessonRef continueWith = all.stream().filter(l -> !completed.contains(l.getId())).findFirst()
                .map(this::lessonRef).orElse(null);
        List<RecentActivity> recent = progress.recentAttempts(userId, 8).stream()
                .map(a -> new RecentActivity(a.activityRef(), a.activityType(), a.score(), a.passed(), a.createdAt()))
                .toList();
        return new Stats(progress.totalPoints(userId), streak.current(), streak.longest(), streak.activeToday(),
                (int) all.stream().filter(l -> completed.contains(l.getId())).count(), all.size(), recent, continueWith);
    }

    // ---------- Actividades ----------

    public ActivityResult submitQuiz(long userId, long lessonId, String blockId, List<Integer> answers) {
        Lesson lesson = findLesson(lessonId);
        if (!(findBlock(lesson, blockId) instanceof Block.Quiz quiz)) {
            throw ApiException.badRequest("Esa actividad no es un quiz.");
        }
        List<QuestionResult> results = new ArrayList<>();
        int correct = 0;
        for (int i = 0; i < quiz.questions().size(); i++) {
            Block.Question q = quiz.questions().get(i);
            Integer given = i < answers.size() ? answers.get(i) : null;
            boolean ok = given != null && given.equals(q.answer());
            if (ok) {
                correct++;
            }
            results.add(new QuestionResult(i, ok, q.answer(), q.explanation()));
        }
        int score = Math.round(100f * correct / quiz.questions().size());
        boolean passed = score >= AiFeedback.PASSING_SCORE;
        int points = recorder.record(userId, ref(lessonId, blockId), "quiz", answers.toString(), score, passed, null,
                quiz.pointsOrDefault(), "Quiz aprobado: " + titleOr(quiz.title(), lesson.getTitle()));
        boolean lessonCompleted = completeIfDone(userId, lesson);
        String summary = "Acertaste %d de %d.".formatted(correct, quiz.questions().size())
                + (passed ? " ¡Bien hecho!" : " Repasa las explicaciones y vuelve a intentarlo.");
        return new ActivityResult(score, passed, points, lessonCompleted, summary, List.of(), List.of(), null, results);
    }

    /**
     * Validaciones rápidas antes de encolar la evaluación: así los errores evidentes (actividad inexistente,
     * límite por hora) se responden al instante en vez de aparecer segundos después.
     */
    public void checkCanEvaluate(long userId, long lessonId, String blockId) {
        Block block = findBlock(findLesson(lessonId), blockId);
        if (!block.isActivity() || block instanceof Block.Quiz) {
            throw ApiException.badRequest("Esa actividad no se evalúa con IA.");
        }
        limiter.acquireEvaluation(userId);
    }

    /** Evalúa con IA un ejercicio de código, caso abierto, diagrama o salida de consola. */
    public ActivityResult evaluate(long userId, long lessonId, String blockId, String answer, String execution) {
        Lesson lesson = findLesson(lessonId);
        Block block = findBlock(lesson, blockId);
        EvaluationRequest request = switch (block) {
            case Block.Code c -> new EvaluationRequest("Ejercicio de código (" + c.language() + ")", c.title(), c.prompt(), c.rubric(),
                    c.expectedOutput() == null ? null : "Salida esperada aproximada:\n" + c.expectedOutput(), withExecution(answer, execution));
            case Block.OpenCase c -> new EvaluationRequest("Caso abierto (argumentación)", c.title(), c.prompt(), c.rubric(),
                    c.minWords() == null ? null : "Extensión mínima sugerida: " + c.minWords() + " palabras", answer);
            case Block.Diagram d -> new EvaluationRequest("Diagrama en sintaxis Mermaid", d.title(), d.prompt(), d.rubric(), null, answer);
            case Block.LocalOutput o -> new EvaluationRequest("Práctica en el IDE local (salida de consola y/o código pegado)",
                    o.title(), o.prompt(), o.rubric(), o.steps() == null ? null : "Pasos que debía seguir:\n- " + String.join("\n- ", o.steps()), answer);
            case Block.Quiz q -> throw ApiException.badRequest("Los quizzes se califican con su propio endpoint.");
            case Block.Markdown m -> throw ApiException.badRequest("Ese bloque no es una actividad.");
        };
        AiFeedback feedback = evaluator.evaluate(request); // fuera de transacción: puede tardar varios segundos
        int points = recorder.record(userId, ref(lessonId, blockId), typeOf(block), answer, feedback.score(), feedback.passed(),
                mapper.writeValueAsString(feedback), block.pointsOrDefault(),
                "Actividad aprobada: " + lesson.getTitle());
        boolean lessonCompleted = completeIfDone(userId, lesson);
        return new ActivityResult(feedback.score(), feedback.passed(), points, lessonCompleted, feedback.summary(),
                feedback.strengths(), feedback.improvements(), feedback.nextStep(), null);
    }

    /** Marca una lección como completada. Solo se permite si todas sus actividades están aprobadas. */
    public CompletionResult complete(long userId, long lessonId) {
        Lesson lesson = findLesson(lessonId);
        if (!allActivitiesPassed(userId, lesson)) {
            throw ApiException.badRequest("Aprueba todas las actividades de la lección para completarla.");
        }
        int points = recorder.completeLesson(userId, lessonId, lesson.getTitle());
        return new CompletionResult(true, points);
    }

    // ---------- Apoyo ----------

    private boolean completeIfDone(long userId, Lesson lesson) {
        if (allActivitiesPassed(userId, lesson)) {
            recorder.completeLesson(userId, lesson.getId(), lesson.getTitle());
            return true;
        }
        return false;
    }

    private boolean allActivitiesPassed(long userId, Lesson lesson) {
        Map<String, ProgressRepository.Progress> saved = progress.findProgressByPrefix(userId, "lesson:" + lesson.getId() + ":");
        return lessonBlocks.activities(lesson).stream()
                .allMatch(b -> {
                    ProgressRepository.Progress p = saved.get(ref(lesson.getId(), b.id()));
                    return p != null && p.passed();
                });
    }

    /** La IA ve la salida real, pero en el historial solo se guarda el código del estudiante. */
    private static String withExecution(String answer, String execution) {
        return execution == null || execution.isBlank() ? answer
                : answer + "\n\n=== RESULTADO AL EJECUTARLO EN EL NAVEGADOR ===\n" + execution;
    }

    private static String typeOf(Block block) {
        return switch (block) {
            case Block.Code c -> "codigo";
            case Block.OpenCase c -> "caso";
            case Block.Diagram d -> "diagrama";
            case Block.LocalOutput o -> "salida";
            case Block.Quiz q -> "quiz";
            case Block.Markdown m -> "markdown";
        };
    }

    private Course findCourse(String slug) {
        return courses.findBySlug(slug).orElseThrow(() -> ApiException.notFound("No encontramos ese curso."));
    }

    private Lesson findLesson(long lessonId) {
        return lessons.findById(lessonId).orElseThrow(() -> ApiException.notFound("No encontramos esa lección."));
    }

    private Block findBlock(Lesson lesson, String blockId) {
        return lessonBlocks.find(lesson, blockId).orElseThrow(() -> ApiException.notFound("No encontramos esa actividad."));
    }

    private CourseSummary summary(Course c, Set<Long> completed) {
        List<Lesson> items = lessons.findByCourseOrderByPositionAsc(c);
        int done = (int) items.stream().filter(l -> completed.contains(l.getId())).count();
        return new CourseSummary(c.getId(), c.getSlug(), c.getTitle(), c.getSummary(), c.getPhase(), c.getIcon(),
                c.isAvailable(), items.size(), done);
    }

    private LessonRef lessonRef(Lesson l) {
        return new LessonRef(l.getCourse().getSlug(), l.getSlug(), l.getTitle());
    }

    private LessonRef nextCourseFirstLesson(Course current) {
        return courses.findAllByOrderByPositionAsc().stream()
                .filter(c -> c.getPosition() > current.getPosition() && c.isAvailable())
                .findFirst()
                .flatMap(c -> lessons.findByCourseOrderByPositionAsc(c).stream().findFirst())
                .map(this::lessonRef)
                .orElse(null);
    }

    private static String titleOr(String title, String fallback) {
        return title == null || title.isBlank() ? fallback : title;
    }
}

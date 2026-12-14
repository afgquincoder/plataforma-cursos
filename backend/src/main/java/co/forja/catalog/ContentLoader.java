package co.forja.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Sincroniza el contenido versionado en {@code resources/content/cursos} con la base de datos al arrancar.
 * El repositorio Git es la fuente de verdad del contenido; la BD guarda una copia para consultar y
 * para enlazar el progreso de cada estudiante.
 */
@Component
public class ContentLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentLoader.class);
    private static final String ROOT = "classpath*:content/cursos/";

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final LessonParser parser;
    private final JsonMapper mapper;
    private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    public ContentLoader(CourseRepository courses, LessonRepository lessons, LessonParser parser, JsonMapper mapper) {
        this.courses = courses;
        this.lessons = lessons;
        this.parser = parser;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        Resource[] courseFiles = resolver.getResources(ROOT + "*/curso.yaml");
        int lessonCount = 0;
        for (Resource courseFile : courseFiles) {
            String folder = folderOf(courseFile);
            Course course = syncCourse(courseFile);
            lessonCount += syncLessons(course, folder);
        }
        log.info("Contenido sincronizado: {} cursos, {} lecciones", courseFiles.length, lessonCount);
    }

    private Course syncCourse(Resource file) throws IOException {
        Map<String, Object> data;
        try (InputStream in = file.getInputStream()) {
            data = LessonParser.yamlLoader().load(in);
        }
        String slug = String.valueOf(data.get("slug"));
        Course course = courses.findBySlug(slug).orElseGet(() -> new Course(slug));
        course.update(
                String.valueOf(data.get("title")),
                String.valueOf(data.getOrDefault("summary", "")),
                String.valueOf(data.getOrDefault("phase", "General")),
                ((Number) data.getOrDefault("position", 0)).intValue(),
                (String) data.get("icon"),
                Boolean.TRUE.equals(data.getOrDefault("available", Boolean.TRUE)));
        return courses.save(course);
    }

    private int syncLessons(Course course, String folder) throws IOException {
        Resource[] files = resolver.getResources(ROOT + folder + "/*.md");
        Arrays.sort(files, Comparator.comparing(Resource::getFilename));
        Set<String> seen = new java.util.HashSet<>();
        int position = 1;
        for (Resource file : files) {
            String source = file.getContentAsString(StandardCharsets.UTF_8);
            LessonParser.ParsedLesson parsed = parser.parse(source, folder + "/" + file.getFilename());
            seen.add(parsed.slug());
            String hash = sha256(source + "#" + position);
            Lesson lesson = lessons.findByCourseAndSlug(course, parsed.slug()).orElseGet(() -> new Lesson(course, parsed.slug()));
            if (!hash.equals(lesson.getContentHash())) {
                String json = mapper.writerFor(mapper.getTypeFactory().constructCollectionType(List.class, Block.class))
                        .writeValueAsString(parsed.blocks());
                lesson.update(parsed.title(), parsed.summary(), position, parsed.minutes(), json, hash);
                lessons.save(lesson);
            }
            position++;
        }
        List<Lesson> removed = lessons.findByCourseOrderByPositionAsc(course).stream()
                .filter(l -> !seen.contains(l.getSlug())).collect(Collectors.toList());
        if (!removed.isEmpty()) {
            log.warn("Eliminando {} lecciones que ya no existen en el contenido del curso {}", removed.size(), course.getSlug());
            lessons.deleteAll(removed);
        }
        return files.length;
    }

    private static String folderOf(Resource courseFile) throws IOException {
        String url = courseFile.getURL().toString();
        String withoutFile = url.substring(0, url.lastIndexOf('/'));
        return withoutFile.substring(withoutFile.lastIndexOf('/') + 1);
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

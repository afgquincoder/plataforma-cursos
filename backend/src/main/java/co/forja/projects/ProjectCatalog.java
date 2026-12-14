package co.forja.projects;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import co.forja.catalog.LessonParser;
import tools.jackson.databind.json.JsonMapper;

/** Catálogo en memoria de los proyectos integradores (contenido versionado en el repo). */
@Component
public class ProjectCatalog {

    private final List<Project> projects;

    public ProjectCatalog(JsonMapper mapper) {
        try {
            Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath*:content/proyectos/*.yaml");
            Arrays.sort(files, Comparator.comparing(Resource::getFilename));
            this.projects = Arrays.stream(files).map(f -> read(f, mapper)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Project read(Resource file, JsonMapper mapper) {
        try (InputStream in = file.getInputStream()) {
            Map<String, Object> data = LessonParser.yamlLoader().load(in);
            return mapper.convertValue(data, Project.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<Project> all() {
        return projects;
    }

    public Optional<Project> find(String slug) {
        return projects.stream().filter(p -> p.slug().equals(slug)).findFirst();
    }
}

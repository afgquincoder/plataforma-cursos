package co.forja.catalog;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Lee los bloques guardados en JSON de una lección. */
@Component
public class LessonBlocks {

    private static final TypeReference<List<Block>> TYPE = new TypeReference<>() {
    };

    private final JsonMapper mapper;

    public LessonBlocks(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public List<Block> of(Lesson lesson) {
        return mapper.readValue(lesson.getBlocksJson(), TYPE);
    }

    public Optional<Block> find(Lesson lesson, String blockId) {
        return of(lesson).stream().filter(b -> b.id().equals(blockId)).findFirst();
    }

    public List<Block> activities(Lesson lesson) {
        return of(lesson).stream().filter(Block::isActivity).toList();
    }
}

package co.forja.catalog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import tools.jackson.databind.json.JsonMapper;

/**
 * Convierte un archivo de lección (.md) en bloques.
 * <ul>
 *   <li>Encabezado YAML entre líneas {@code ---}: slug, title, summary, minutes.</li>
 *   <li>Cuerpo Markdown normal = teoría.</li>
 *   <li>Bloques cercados con un tipo de actividad (```quiz, ```codigo, ```caso, ```diagrama, ```salida)
 *       contienen YAML con la definición de la actividad.</li>
 * </ul>
 * Así el contenido se lee bien en GitHub y es fácil de revisar y corregir.
 */
@Component
public class LessonParser {

    private static final Set<String> ACTIVITY_TYPES = Set.of("quiz", "codigo", "caso", "diagrama", "salida");
    private static final Pattern FENCE_START = Pattern.compile("^```([a-z]+)\\s*$");

    public record ParsedLesson(String slug, String title, String summary, int minutes, List<Block> blocks) {
    }

    private final JsonMapper mapper;

    public LessonParser(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public ParsedLesson parse(String source, String fileName) {
        String text = source.replace("\r\n", "\n");
        if (!text.startsWith("---\n")) {
            throw new IllegalArgumentException(fileName + ": falta el encabezado YAML (---)");
        }
        int end = text.indexOf("\n---\n", 4);
        if (end < 0) {
            throw new IllegalArgumentException(fileName + ": el encabezado YAML no está cerrado");
        }
        Map<String, Object> meta = yaml().load(text.substring(4, end));
        String body = text.substring(end + 5);

        List<Block> blocks = parseBody(body, fileName);
        return new ParsedLesson(
                required(meta, "slug", fileName),
                required(meta, "title", fileName),
                String.valueOf(meta.getOrDefault("summary", "")),
                meta.get("minutes") instanceof Number n ? n.intValue() : 10,
                blocks);
    }

    private List<Block> parseBody(String body, String fileName) {
        List<Block> blocks = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        StringBuilder markdown = new StringBuilder();
        String[] lines = body.split("\n", -1);
        int mdCounter = 0;

        for (int i = 0; i < lines.length; i++) {
            Matcher m = FENCE_START.matcher(lines[i]);
            if (m.matches() && ACTIVITY_TYPES.contains(m.group(1))) {
                mdCounter = flushMarkdown(markdown, blocks, mdCounter);
                String type = m.group(1);
                StringBuilder yamlText = new StringBuilder();
                i++;
                while (i < lines.length && !lines[i].matches("^```\\s*$")) {
                    yamlText.append(lines[i]).append('\n');
                    i++;
                }
                if (i >= lines.length) {
                    throw new IllegalArgumentException(fileName + ": bloque ```" + type + " sin cerrar");
                }
                Map<String, Object> data = yaml().load(yamlText.toString());
                data.put("type", type);
                Block block = mapper.convertValue(data, Block.class);
                validate(block, fileName, ids);
                blocks.add(block);
            } else {
                markdown.append(lines[i]).append('\n');
            }
        }
        flushMarkdown(markdown, blocks, mdCounter);
        return blocks;
    }

    private static int flushMarkdown(StringBuilder markdown, List<Block> blocks, int counter) {
        String content = markdown.toString().strip();
        markdown.setLength(0);
        if (content.isEmpty()) {
            return counter;
        }
        blocks.add(new Block.Markdown("md" + (counter + 1), content));
        return counter + 1;
    }

    private static void validate(Block block, String fileName, Set<String> ids) {
        if (block.id() == null || block.id().isBlank()) {
            throw new IllegalArgumentException(fileName + ": toda actividad necesita un id");
        }
        if (!ids.add(block.id())) {
            throw new IllegalArgumentException(fileName + ": id de actividad repetido: " + block.id());
        }
        if (block instanceof Block.Quiz quiz) {
            if (quiz.questions() == null || quiz.questions().isEmpty()) {
                throw new IllegalArgumentException(fileName + ": el quiz " + quiz.id() + " no tiene preguntas");
            }
            for (Block.Question q : quiz.questions()) {
                if (q.answer() == null || q.options() == null || q.answer() < 0 || q.answer() >= q.options().size()) {
                    throw new IllegalArgumentException(fileName + ": respuesta inválida en " + quiz.id() + ": " + q.prompt());
                }
            }
        }
    }

    private static String required(Map<String, Object> meta, String key, String fileName) {
        Object value = meta.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException(fileName + ": falta '" + key + "' en el encabezado");
        }
        return value.toString();
    }

    /** SafeConstructor: el YAML solo produce mapas, listas y valores simples (nunca objetos arbitrarios). */
    public static Yaml yamlLoader() {
        return yaml();
    }

    static Yaml yaml() {
        return new Yaml(new SafeConstructor(new LoaderOptions()));
    }
}

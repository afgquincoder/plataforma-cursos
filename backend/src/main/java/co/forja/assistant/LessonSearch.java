package co.forja.assistant;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Búsqueda por palabras (TF-IDF). Las palabras que están en casi todas las lecciones ("para", "código") pesan
 * casi cero, así que no hace falta una lista de palabras vacías. Con decenas de lecciones basta y sobra.
 */
final class LessonSearch {

    private LessonSearch() {
    }

    /** @return índices de los textos relacionados con la consulta, del más al menos parecido. */
    static List<Integer> rank(List<String> texts, String query) {
        Set<String> terms = words(query).collect(Collectors.toSet());
        List<Map<String, Long>> counts = texts.stream()
                .map(t -> words(t).filter(terms::contains).collect(Collectors.groupingBy(w -> w, Collectors.counting())))
                .toList();
        Map<String, Double> weight = new HashMap<>();
        for (String term : terms) {
            long containing = counts.stream().filter(c -> c.containsKey(term)).count();
            if (containing > 0) {
                weight.put(term, Math.log((double) texts.size() / containing));
            }
        }
        double[] scores = counts.stream().mapToDouble(c -> c.entrySet().stream()
                .mapToDouble(e -> weight.get(e.getKey()) * e.getValue() / (e.getValue() + 1.5)).sum()).toArray();
        List<Integer> ranked = new ArrayList<>();
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] > 0) {
                ranked.add(i);
            }
        }
        ranked.sort(Comparator.comparingDouble((Integer i) -> scores[i]).reversed());
        return ranked;
    }

    /** Sin tildes, en minúsculas y sin la "s" del plural: "Métodos" y "metodo" son la misma palabra. */
    private static Stream<String> words(String text) {
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return Arrays.stream(plain.split("[^a-z0-9]+")).filter(w -> w.length() > 1)
                .map(w -> w.length() > 3 && w.endsWith("s") ? w.substring(0, w.length() - 1) : w);
    }
}

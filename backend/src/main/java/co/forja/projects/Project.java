package co.forja.projects;

import java.util.List;

/** Proyecto integrador de portafolio. Se define en {@code resources/content/proyectos/*.yaml}. */
public record Project(String slug, String title, String tagline, String description, String domain,
                      String difficulty, Integer weeks, List<String> stack, List<String> skills,
                      List<Milestone> milestones) {

    public record Milestone(String id, String title, String description, List<String> deliverables,
                            Integer points, String rubric) {

        public int pointsOrDefault() {
            return points == null ? 50 : points;
        }

        Milestone forStudent() {
            return new Milestone(id, title, description, deliverables, points, null);
        }
    }

    public Project forStudent() {
        return new Project(slug, title, tagline, description, domain, difficulty, weeks, stack, skills,
                milestones.stream().map(Milestone::forStudent).toList());
    }
}

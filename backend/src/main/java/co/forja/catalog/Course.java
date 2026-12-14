package co.forja.catalog;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String summary;

    @Column(nullable = false)
    private String phase;

    @Column(nullable = false)
    private int position;

    private String icon;

    @Column(nullable = false)
    private boolean available;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Course() {
    }

    public Course(String slug) {
        this.slug = slug;
    }

    public void update(String title, String summary, String phase, int position, String icon, boolean available) {
        this.title = title;
        this.summary = summary;
        this.phase = phase;
        this.position = position;
        this.icon = icon;
        this.available = available;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getPhase() { return phase; }
    public int getPosition() { return position; }
    public String getIcon() { return icon; }
    public boolean isAvailable() { return available; }
}

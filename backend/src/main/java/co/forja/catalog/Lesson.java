package co.forja.catalog;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lesson")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(nullable = false)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String summary;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private int minutes;

    @Column(name = "blocks_json", nullable = false)
    private String blocksJson;

    @Column(name = "content_hash", nullable = false)
    private String contentHash;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected Lesson() {
    }

    public Lesson(Course course, String slug) {
        this.course = course;
        this.slug = slug;
    }

    public void update(String title, String summary, int position, int minutes, String blocksJson, String contentHash) {
        this.title = title;
        this.summary = summary;
        this.position = position;
        this.minutes = minutes;
        this.blocksJson = blocksJson;
        this.contentHash = contentHash;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Course getCourse() { return course; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public int getPosition() { return position; }
    public int getMinutes() { return minutes; }
    public String getBlocksJson() { return blocksJson; }
    public String getContentHash() { return contentHash; }
}

package cm.savoirplus.billing.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Une notification « nouvelle leçon » envoyée à un élève (table créée par V1__init.sql). */
@Entity
@Table(name = "notification", schema = "abonnement")
public class Notification {
    public static final String NOUVELLE_LECON = "nouvelle_lecon";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "lesson_id", nullable = false)
    private Integer lessonId;

    @Column(nullable = false, length = 20)
    private String type = NOUVELLE_LECON;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    /** null tant que l'élève ne l'a pas lue. */
    @Column(name = "read_at")
    private Instant readAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getLessonId() { return lessonId; }
    public void setLessonId(Integer lessonId) { this.lessonId = lessonId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
}

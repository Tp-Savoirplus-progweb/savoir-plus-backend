package cm.savoirplus.learning.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lesson_like", schema = "interactions")
public class LessonLike {

    @EmbeddedId
    private LessonLikeId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public LessonLike() {
    }

    public LessonLike(LessonLikeId id) {
        this.id = id;
    }

    public LessonLike(Integer userId, Integer lessonId) {
        this.id = new LessonLikeId(userId, lessonId);
    }

    public LessonLikeId getId() {
        return id;
    }

    public void setId(LessonLikeId id) {
        this.id = id;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getUserId() {
        return id != null ? id.getUserId() : null;
    }

    public Integer getLessonId() {
        return id != null ? id.getLessonId() : null;
    }
}

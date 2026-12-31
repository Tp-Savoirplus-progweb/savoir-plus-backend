package cm.savoirplus.learning.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lesson_progress", schema = "interactions")
public class LessonProgress {

    @EmbeddedId
    private LessonProgressId id;

    @Column(name = "chapter_id", nullable = false)
    private Integer chapterId;

    @Column(name = "last_position_seconds", nullable = false)
    private Integer lastPositionSeconds;

    @Column(name = "watched_seconds", nullable = false)
    private Integer watchedSeconds;

    @Column(name = "is_completed", nullable = false)
    private boolean completed;

    @Column(name = "first_viewed_at", nullable = false, updatable = false)
    private OffsetDateTime firstViewedAt;

    @Column(name = "last_viewed_at", nullable = false)
    private OffsetDateTime lastViewedAt;

    public LessonProgress() {
    }

    public LessonProgressId getId() {
        return id;
    }

    public Integer getChapterId() {
        return chapterId;
    }

    public Integer getLastPositionSeconds() {
        return lastPositionSeconds;
    }

    public Integer getWatchedSeconds() {
        return watchedSeconds;
    }

    public boolean isCompleted() {
        return completed;
    }

    public OffsetDateTime getFirstViewedAt() {
        return firstViewedAt;
    }

    public OffsetDateTime getLastViewedAt() {
        return lastViewedAt;
    }
}

package cm.savoirplus.learning.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "watch_later", schema = "interactions")
public class WatchLater {

    @EmbeddedId
    private WatchLaterId id;

    @Column(name = "added_at", nullable = false, updatable = false)
    private OffsetDateTime addedAt;

    public WatchLater() {
    }

    public WatchLater(WatchLaterId id) {
        this.id = id;
    }

    public WatchLater(Integer userId, Integer lessonId) {
        this.id = new WatchLaterId(userId, lessonId);
    }

    public WatchLaterId getId() {
        return id;
    }

    public OffsetDateTime getAddedAt() {
        return addedAt;
    }
}

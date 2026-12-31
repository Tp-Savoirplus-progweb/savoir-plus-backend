package cm.savoirplus.billing.repository;

import cm.savoirplus.billing.model.Notification;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUserId(Integer userId, Pageable pageable);
    long countByUserIdAndReadAtIsNull(Integer userId);
    /** Cherche par numéro ET par élève : on ne trouve jamais celle d'un autre. */
    Optional<Notification> findByIdAndUserId(Long id, Integer userId);
    boolean existsByUserIdAndLessonIdAndType(Integer userId, Integer lessonId, String type);

    @Modifying
    @Query("UPDATE Notification n SET n.readAt = :now WHERE n.userId = :userId AND n.readAt IS NULL")
    int markAllRead(@Param("userId") Integer userId, @Param("now") Instant now);
}

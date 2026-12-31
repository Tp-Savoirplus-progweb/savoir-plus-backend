package cm.savoirplus.learning.repository;

import cm.savoirplus.learning.entity.WatchLater;
import cm.savoirplus.learning.entity.WatchLaterId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WatchLaterRepository extends JpaRepository<WatchLater, WatchLaterId> {

    List<WatchLater> findByIdUserIdOrderByAddedAtDesc(Integer userId);

    @Modifying
    @Query(value = """
            insert into interactions.watch_later (user_id, lesson_id, added_at)
            values (:userId, :lessonId, now())
            on conflict do nothing
            """, nativeQuery = true)
    void insertIgnore(@Param("userId") Integer userId, @Param("lessonId") Integer lessonId);

    @Modifying
    @Query(value = "delete from interactions.watch_later where user_id = :userId and lesson_id = :lessonId",
            nativeQuery = true)
    void deleteByUserAndLesson(@Param("userId") Integer userId, @Param("lessonId") Integer lessonId);
}

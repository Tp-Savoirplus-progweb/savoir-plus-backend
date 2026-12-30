package cm.savoirplus.learning.repository;

import cm.savoirplus.learning.entity.LessonProgress;
import cm.savoirplus.learning.entity.LessonProgressId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, LessonProgressId> {

    @Modifying
    @Query(value = """
            insert into interactions.lesson_progress
                (user_id, lesson_id, chapter_id, last_position_seconds, watched_seconds,
                 is_completed, first_viewed_at, last_viewed_at)
            values (:userId, :lessonId, :chapterId, :lastPositionSeconds, 0, false, now(), now())
            on conflict do nothing
            """, nativeQuery = true)
    int insertIgnore(
            @Param("userId") Integer userId,
            @Param("lessonId") Integer lessonId,
            @Param("chapterId") Integer chapterId,
            @Param("lastPositionSeconds") Integer lastPositionSeconds
    );

    @Modifying
    @Query(value = """
            update interactions.lesson_progress
            set chapter_id = :chapterId,
                last_position_seconds = :lastPositionSeconds,
                last_viewed_at = now()
            where user_id = :userId and lesson_id = :lessonId
            """, nativeQuery = true)
    int updatePosition(
            @Param("userId") Integer userId,
            @Param("lessonId") Integer lessonId,
            @Param("chapterId") Integer chapterId,
            @Param("lastPositionSeconds") Integer lastPositionSeconds
    );
}

package cm.savoirplus.learning.repository;

import cm.savoirplus.learning.entity.LessonLike;
import cm.savoirplus.learning.entity.LessonLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonLikeRepository extends JpaRepository<LessonLike, LessonLikeId> {

    @Query("select count(l) from LessonLike l where l.id.lessonId = :lessonId")
    long countByLessonId(@Param("lessonId") Integer lessonId);

    @Modifying
    @Query(value = """
            insert into interactions.lesson_like (user_id, lesson_id, created_at)
            values (:userId, :lessonId, now())
            on conflict do nothing
            """, nativeQuery = true)
    void insertIgnore(@Param("userId") Integer userId, @Param("lessonId") Integer lessonId);

    @Modifying
    @Query(value = "delete from interactions.lesson_like where user_id = :userId and lesson_id = :lessonId",
            nativeQuery = true)
    void deleteByUserAndLesson(@Param("userId") Integer userId, @Param("lessonId") Integer lessonId);
}

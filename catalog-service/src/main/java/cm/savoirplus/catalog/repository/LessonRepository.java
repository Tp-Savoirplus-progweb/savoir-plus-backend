package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.Lesson;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, Integer> {

    List<Lesson> findByChapterIdOrderByPositionAscIdAsc(Integer chapterId);

    List<Lesson> findByChapterIdAndStatusOrderByPositionAscIdAsc(Integer chapterId, String status);

    List<Lesson> findAllByOrderByCreatedAtDescIdDesc();

    List<Lesson> findByStatusOrderByPublishedAtDescIdDesc(String status);

    long countByChapterId(Integer chapterId);

    long countByChapterIdAndStatus(Integer chapterId, String status);

    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.chapter.classId = :classId")
    long countByClassId(@Param("classId") Integer classId);

    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.chapter.subjectId = :subjectId")
    long countBySubjectId(@Param("subjectId") Integer subjectId);

    @Modifying
    @Query("UPDATE Lesson l SET l.viewCount = l.viewCount + 1 WHERE l.id = :lessonId")
    int incrementViewCount(@Param("lessonId") Integer lessonId);
}


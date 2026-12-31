package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.dto.StatisticsDtos.PopularLesson;
import cm.savoirplus.catalog.entity.Lesson;
import java.util.List;
import org.springframework.data.domain.Pageable;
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

    // Statistiques de l'admin : la base compte et additionne elle-même.
    long countByStatus(String status);

    /** COALESCE donne 0 quand il n'y a aucune leçon (au lieu de null). */
    @Query("SELECT COALESCE(SUM(l.viewCount), 0) FROM Lesson l")
    long sumViewCount();

    /** Leçons publiées les plus vues ; à égalité, la plus récente d'abord. */
    @Query("""
            SELECT new cm.savoirplus.catalog.dto.StatisticsDtos$PopularLesson(
                l.id, l.title, c.name, s.name, s.colorHex, l.viewCount)
            FROM Lesson l
            JOIN l.chapter ch
            JOIN SchoolClass c ON c.id = ch.classId
            JOIN Subject s ON s.id = ch.subjectId
            WHERE l.status = 'publiee'
            ORDER BY l.viewCount DESC, l.publishedAt DESC, l.id DESC
            """)
    List<PopularLesson> findPopular(Pageable pageable);
}


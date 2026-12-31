package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.Chapter;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterRepository extends JpaRepository<Chapter, Integer> {
    List<Chapter> findByClassIdAndSubjectIdOrderByPositionAscIdAsc(Integer classId, Integer subjectId);
    List<Chapter> findByClassIdOrderBySubjectIdAscPositionAscIdAsc(Integer classId);
    List<Chapter> findAllByOrderByClassIdAscSubjectIdAscPositionAscIdAsc();
    boolean existsByClassIdAndSubjectIdAndTitleIgnoreCase(Integer classId, Integer subjectId, String title);
    long countByClassIdAndSubjectId(Integer classId, Integer subjectId);
}


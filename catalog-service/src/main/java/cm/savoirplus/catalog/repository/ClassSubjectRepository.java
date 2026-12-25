package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.ClassSubject;
import cm.savoirplus.catalog.entity.ClassSubjectId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassSubjectRepository extends JpaRepository<ClassSubject, ClassSubjectId> {
    List<ClassSubject> findByIdClassId(Integer classId);
    List<ClassSubject> findByIdSubjectId(Integer subjectId);
    boolean existsByIdClassIdAndIdSubjectId(Integer classId, Integer subjectId);
    void deleteByIdClassIdAndIdSubjectId(Integer classId, Integer subjectId);
}


package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.Subject;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Integer> {
    List<Subject> findAllByOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}


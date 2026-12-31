package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.Cycle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CycleRepository extends JpaRepository<Cycle, Integer> {
    List<Cycle> findByEducationalSystemIdOrderByPositionAscIdAsc(Integer educationalSystemId);
    List<Cycle> findAllByOrderByEducationalSystemIdAscPositionAscIdAsc();
    boolean existsByEducationalSystemIdAndNameIgnoreCase(Integer educationalSystemId, String name);
}


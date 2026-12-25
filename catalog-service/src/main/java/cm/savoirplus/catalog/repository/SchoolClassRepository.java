package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.SchoolClass;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Integer> {
    List<SchoolClass> findByCycleIdOrderByPositionAscIdAsc(Integer cycleId);
    List<SchoolClass> findAllByOrderByCycleIdAscPositionAscIdAsc();
    boolean existsByCycleIdAndNameIgnoreCase(Integer cycleId, String name);
}


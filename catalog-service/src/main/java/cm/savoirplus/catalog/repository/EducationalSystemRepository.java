package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.EducationalSystem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EducationalSystemRepository extends JpaRepository<EducationalSystem, Integer> {
    List<EducationalSystem> findByCountryIdOrderByNameAsc(Integer countryId);
    List<EducationalSystem> findAllByOrderByCountryIdAscNameAsc();
    boolean existsByCountryIdAndNameIgnoreCase(Integer countryId, String name);
}


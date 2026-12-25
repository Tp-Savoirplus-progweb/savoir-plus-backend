package cm.savoirplus.catalog.repository;

import cm.savoirplus.catalog.entity.Country;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Integer> {
    List<Country> findAllByOrderByNameAsc();
    boolean existsByCodeIgnoreCase(String code);
}


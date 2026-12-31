package cm.savoirplus.auth.repository;

import cm.savoirplus.auth.entity.AppUser;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByRole(String role);

    // Statistiques : Spring écrit la requête à partir du nom de la méthode.
    long countByRole(String role);

    long countByRoleAndCreatedAtGreaterThanEqual(String role, OffsetDateTime debut);

    List<AppUser> findTop4ByRoleOrderByCreatedAtDescIdDesc(String role);

    /**
     * Élèves filtrés. search vide = pas de recherche (jamais null, à cause de LOWER).
     * classId ou active à null = pas de filtre.
     */
    @Query("""
            SELECT u FROM AppUser u
            WHERE u.role = 'eleve'
              AND (LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:classId IS NULL OR u.classId = :classId)
              AND (:active IS NULL OR u.isActive = :active)
            """)
    Page<AppUser> searchStudents(@Param("search") String search,
                                 @Param("classId") Integer classId,
                                 @Param("active") Boolean active,
                                 Pageable pageable);
}

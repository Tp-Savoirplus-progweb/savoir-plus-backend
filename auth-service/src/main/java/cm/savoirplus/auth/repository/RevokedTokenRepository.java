package cm.savoirplus.auth.repository;

import cm.savoirplus.auth.entity.RevokedToken;
import java.time.OffsetDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, String> {

    boolean existsByJti(String jti);

    @Query("DELETE FROM RevokedToken t WHERE t.expiresAt < :now")
    void deleteExpired(@Param("now") OffsetDateTime now);
}

package cm.savoirplus.billing.repository;

import cm.savoirplus.billing.model.Subscription;
import cm.savoirplus.billing.model.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Integer> {
    Optional<Subscription> findFirstByUserIdAndStatusInOrderByEndsAtDesc(Integer userId, List<SubscriptionStatus> statuses);
    List<Subscription> findByUserIdOrderByStartedAtDesc(Integer userId);
    List<Subscription> findAllByStatusAndEndsAtBefore(SubscriptionStatus status, Instant before);
    long countByStatus(SubscriptionStatus status);
}

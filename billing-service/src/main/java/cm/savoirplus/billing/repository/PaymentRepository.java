package cm.savoirplus.billing.repository;

import cm.savoirplus.billing.model.SimulatedPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<SimulatedPayment, Integer> {
    Optional<SimulatedPayment> findByReference(String reference);
    List<SimulatedPayment> findBySubscriptionUserIdOrderByCreatedAtDesc(Integer userId);
    List<SimulatedPayment> findAllByOrderByCreatedAtDesc();
}

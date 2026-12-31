package cm.savoirplus.billing;

import cm.savoirplus.billing.dto.BillingDtos;
import cm.savoirplus.billing.model.*;
import cm.savoirplus.billing.repository.*;
import cm.savoirplus.billing.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BillingServiceTest {
    SubscriptionPlanRepository plans;
    SubscriptionRepository subscriptions;
    PaymentRepository payments;
    BillingService service;

    @BeforeEach
    void setUp() {
        plans = Mockito.mock(SubscriptionPlanRepository.class);
        subscriptions = Mockito.mock(SubscriptionRepository.class);
        payments = Mockito.mock(PaymentRepository.class);
        service = new BillingService(plans, subscriptions, payments);
    }

    @Test
    void subscriptionCalculatesEndDate() {
        SubscriptionPlan plan = plan(30, 1000);
        Mockito.when(plans.findById(2)).thenReturn(Optional.of(plan));
        Mockito.when(subscriptions.findFirstByUserIdAndStatusInOrderByEndsAtDesc(Mockito.eq(10), Mockito.anyList()))
            .thenReturn(Optional.empty());
        Mockito.when(subscriptions.save(Mockito.any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillingDtos.SubscriptionResponse result = service.subscribe(10, new BillingDtos.SubscriptionRequest(2));

        assertEquals("PENDING", result.status());
        assertTrue(result.endsAt().isAfter(result.startedAt()));
        assertTrue(result.endsAt().toEpochMilli() - result.startedAt().toEpochMilli() >= 29 * 24 * 60 * 60 * 1000L);
    }

    @Test
    void successfulSimulationActivatesSubscriptionAndCreatesPayment() {
        SubscriptionPlan plan = plan(30, 1000);
        Subscription subscription = new Subscription();
        subscription.setId(7);
        subscription.setUserId(10);
        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.PENDING);
        subscription.setStartedAt(Instant.now());
        subscription.setEndsAt(Instant.now().plus(java.time.Duration.ofDays(30)));

        Mockito.when(subscriptions.findById(7)).thenReturn(Optional.of(subscription));
        Mockito.when(subscriptions.save(Mockito.any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(payments.save(Mockito.any(SimulatedPayment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillingDtos.PaymentResponse result = service.simulate(10, new BillingDtos.PaymentRequest(7, "MTN_MOMO", "670000000", "SUCCESS"));

        assertEquals("SUCCESS", result.status());
        assertEquals("MTN_MOMO", result.provider());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertTrue(result.reference().startsWith("SP-"));
    }

    @Test
    void anotherUserCannotAccessSubscription() {
        Subscription subscription = new Subscription();
        subscription.setId(7);
        subscription.setUserId(10);
        subscription.setPlan(plan(30, 1000));

        Mockito.when(subscriptions.findById(7)).thenReturn(Optional.of(subscription));

        assertThrows(NotFoundException.class, () -> service.findOwned(11, 7));
    }

    private SubscriptionPlan plan(int duration, int price) {
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setId(2);
        plan.setCode("mensuel");
        plan.setName("Mensuel");
        plan.setPriceFcfa(price);
        plan.setCurrency("FCFA");
        plan.setDurationDays(duration);
        plan.setPlanType("mensuel");
        plan.setActive(true);
        plan.setCreatedAt(Instant.now());
        plan.setUpdatedAt(Instant.now());
        return plan;
    }
}

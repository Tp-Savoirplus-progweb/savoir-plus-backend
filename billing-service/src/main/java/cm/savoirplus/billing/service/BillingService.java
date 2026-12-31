package cm.savoirplus.billing.service;

import cm.savoirplus.billing.*;
import cm.savoirplus.billing.dto.BillingDtos.*;
import cm.savoirplus.billing.model.*;
import cm.savoirplus.billing.repository.*;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
public class BillingService {
    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;

    public BillingService(SubscriptionPlanRepository planRepository,
                          SubscriptionRepository subscriptionRepository,
                          PaymentRepository paymentRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.paymentRepository = paymentRepository;
    }

    public PageResponse<PlanResponse> plans(int page, int size) {
        Page<SubscriptionPlan> result = planRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "priceFcfa")));
        return new PageResponse<>(result.getContent().stream().map(this::planResponse).toList(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public PlanResponse plan(Integer id) {
        return planResponse(planRepository.findById(id).orElseThrow(() -> new NotFoundException("Formule introuvable")));
    }

    public PlanResponse createPlan(PlanRequest request) {
        if (planRepository.findByCode(request.code()).isPresent()) throw new BadRequestException("Ce code de formule existe déjà");
        SubscriptionPlan plan = new SubscriptionPlan();
        applyPlan(plan, request);
        plan.setCreatedAt(Instant.now());
        plan.setUpdatedAt(Instant.now());
        return planResponse(planRepository.save(plan));
    }

    public PlanResponse updatePlan(Integer id, PlanRequest request) {
        SubscriptionPlan plan = planRepository.findById(id).orElseThrow(() -> new NotFoundException("Formule introuvable"));
        if (!plan.getCode().equals(request.code()) && planRepository.findByCode(request.code()).isPresent()) {
            throw new BadRequestException("Ce code de formule existe déjà");
        }
        applyPlan(plan, request);
        plan.setUpdatedAt(Instant.now());
        return planResponse(planRepository.save(plan));
    }

    private void applyPlan(SubscriptionPlan plan, PlanRequest request) {
        plan.setCode(request.code());
        plan.setName(request.name());
        plan.setDescription(request.description());
        plan.setPriceFcfa(request.priceFcfa());
        plan.setCurrency(request.currency() == null || request.currency().isBlank() ? "FCFA" : request.currency().toUpperCase());
        plan.setDurationDays(request.durationDays());
        plan.setPlanType(request.planType());
        plan.setBenefits(request.benefits());
        plan.setActive(request.active());
    }

    public PlanResponse setPlanStatus(Integer id, boolean active) {
        SubscriptionPlan plan = planRepository.findById(id).orElseThrow(() -> new NotFoundException("Formule introuvable"));
        plan.setActive(active);
        plan.setUpdatedAt(Instant.now());
        return planResponse(planRepository.save(plan));
    }

    @Transactional
    public SubscriptionResponse subscribe(Integer userId, SubscriptionRequest request) {
        SubscriptionPlan plan = planRepository.findById(request.planId()).orElseThrow(() -> new NotFoundException("Formule introuvable"));
        if (!plan.isActive()) throw new BadRequestException("Cette formule n'est pas disponible");
        subscriptionRepository.findFirstByUserIdAndStatusInOrderByEndsAtDesc(userId,
            List.of(SubscriptionStatus.PENDING, SubscriptionStatus.ACTIVE)).ifPresent(existing -> {
                if (existing.getEndsAt().isAfter(Instant.now()) && existing.getStatus() == SubscriptionStatus.ACTIVE) {
                    throw new BadRequestException("Vous avez déjà un abonnement actif");
                }
            });

        Instant start = Instant.now();
        Instant end = start.plus(Duration.ofDays(plan.getDurationDays()));
        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setPlan(plan);
        subscription.setStatus(plan.getPriceFcfa() == 0 ? SubscriptionStatus.ACTIVE : SubscriptionStatus.PENDING);
        subscription.setStartedAt(start);
        subscription.setEndsAt(end);
        subscription.setUpdatedAt(start);
        return subscriptionResponse(subscriptionRepository.save(subscription));
    }

    public SubscriptionResponse current(Integer userId) {
        return subscriptionRepository.findFirstByUserIdAndStatusInOrderByEndsAtDesc(userId,
            List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.PENDING, SubscriptionStatus.CANCELLED))
            .map(subscription -> {
                if (subscription.getStatus() == SubscriptionStatus.ACTIVE && subscription.getEndsAt().isBefore(Instant.now())) {
                    subscription.setStatus(SubscriptionStatus.EXPIRED);
                    subscription.setUpdatedAt(Instant.now());
                    subscriptionRepository.save(subscription);
                }
                return subscriptionResponse(subscription);
            })
            .orElseThrow(() -> new NotFoundException("Aucun abonnement trouvé"));
    }

    public SubscriptionResponse findOwned(Integer userId, Integer id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow(() -> new NotFoundException("Abonnement introuvable"));
        if (!subscription.getUserId().equals(userId)) throw new NotFoundException("Abonnement introuvable");
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE && subscription.getEndsAt().isBefore(Instant.now())) {
            subscription.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(subscription);
        }
        return subscriptionResponse(subscription);
    }

    public List<SubscriptionResponse> history(Integer userId) {
        return subscriptionRepository.findByUserIdOrderByStartedAtDesc(userId).stream()
            .map(this::subscriptionResponse).toList();
    }

    public SubscriptionResponse cancel(Integer userId, Integer id) {
        Subscription subscription = subscriptionRepository.findById(id).orElseThrow(() -> new NotFoundException("Abonnement introuvable"));
        if (!subscription.getUserId().equals(userId)) throw new NotFoundException("Abonnement introuvable");
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE && subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new BadRequestException("Cet abonnement ne peut pas être annulé");
        }
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(Instant.now());
        subscription.setUpdatedAt(Instant.now());
        return subscriptionResponse(subscriptionRepository.save(subscription));
    }

    @Transactional
    public PaymentResponse simulate(Integer userId, PaymentRequest request) {
        Subscription subscription = subscriptionRepository.findById(request.subscriptionId()).orElseThrow(() -> new NotFoundException("Abonnement introuvable"));
        if (!subscription.getUserId().equals(userId)) throw new NotFoundException("Abonnement introuvable");
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE) throw new BadRequestException("Cet abonnement est déjà actif");

        String scenario = request.scenario() == null ? "SUCCESS" : request.scenario().toUpperCase();
        String reference = "SP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        SimulatedPayment payment = new SimulatedPayment();
        payment.setSubscription(subscription);
        payment.setAmount(subscription.getPlan().getPriceFcfa());
        payment.setCurrency(subscription.getPlan().getCurrency());
        payment.setProvider(normalizeProvider(request.provider()));
        payment.setPhoneMasked(maskPhone(request.phone()));
        payment.setReference(reference);
        payment.setScenario(scenario);

        if ("SUCCESS".equals(scenario)) {
            payment.setStatus("SUCCESS");
            payment.setResultMessage("Simulation réussie : abonnement activé.");
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setExternalReference(reference);
            subscription.setStartedAt(Instant.now());
            subscription.setEndsAt(subscription.getStartedAt().plus(Duration.ofDays(subscription.getPlan().getDurationDays())));
            subscription.setUpdatedAt(Instant.now());
            subscriptionRepository.save(subscription);
        } else if ("FAILED".equals(scenario)) {
            payment.setStatus("FAILED");
            payment.setResultMessage("Simulation échouée : aucun argent réel n'a été transféré.");
            subscription.setStatus(SubscriptionStatus.FAILED);
            subscription.setUpdatedAt(Instant.now());
            subscriptionRepository.save(subscription);
        } else {
            payment.setStatus("PENDING");
            payment.setResultMessage("Simulation en attente. Aucun transfert réel effectué.");
            subscription.setStatus(SubscriptionStatus.PENDING);
            subscriptionRepository.save(subscription);
        }
        return paymentResponse(paymentRepository.save(payment));
    }

    public List<PaymentResponse> payments(Integer userId) {
        return paymentRepository.findBySubscriptionUserIdOrderByCreatedAtDesc(userId).stream().map(this::paymentResponse).toList();
    }

    public PaymentResponse paymentReference(Integer userId, String reference) {
        SimulatedPayment payment = paymentRepository.findByReference(reference).orElseThrow(() -> new NotFoundException("Transaction introuvable"));
        if (!payment.getSubscription().getUserId().equals(userId)) throw new NotFoundException("Transaction introuvable");
        return paymentResponse(payment);
    }

    public PageResponse<SubscriptionResponse> adminSubscriptions(int page, int size) {
        Page<Subscription> result = subscriptionRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startedAt")));
        return new PageResponse<>(result.getContent().stream().map(this::subscriptionResponse).toList(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public PageResponse<PaymentResponse> adminPayments(int page, int size) {
        Page<SimulatedPayment> result = paymentRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PageResponse<>(result.getContent().stream().map(this::paymentResponse).toList(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public StatisticsResponse statistics() {
        return new StatisticsResponse(
            subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE),
            subscriptionRepository.countByStatus(SubscriptionStatus.CANCELLED),
            subscriptionRepository.countByStatus(SubscriptionStatus.EXPIRED),
            subscriptionRepository.countByStatus(SubscriptionStatus.FAILED),
            subscriptionRepository.countByStatus(SubscriptionStatus.PENDING),
            paymentRepository.findAll().stream().filter(p -> "SUCCESS".equals(p.getStatus())).count(),
            paymentRepository.findAll().stream().filter(p -> "FAILED".equals(p.getStatus())).count());
    }

    @Scheduled(fixedDelayString = "${savoirplus.billing.expiration-check-ms:3600000}")
    @Transactional
    public void expireSubscriptions() {
        Instant now = Instant.now();
        for (Subscription subscription : subscriptionRepository.findAllByStatusAndEndsAtBefore(SubscriptionStatus.ACTIVE, now)) {
            subscription.setStatus(SubscriptionStatus.EXPIRED);
            subscription.setUpdatedAt(now);
            subscriptionRepository.save(subscription);
        }
    }

    private String normalizeProvider(String provider) {
        if (provider.toUpperCase().contains("MTN")) return "MTN_MOMO";
        return "ORANGE_MONEY";
    }

    private String maskPhone(String phone) {
        if (phone.length() <= 4) return "****";
        return phone.substring(0, 2) + "***" + phone.substring(phone.length() - 2);
    }

    private PlanResponse planResponse(SubscriptionPlan plan) {
        return new PlanResponse(plan.getId(), plan.getCode(), plan.getName(), plan.getDescription(), plan.getPriceFcfa(),
            plan.getCurrency(), plan.getDurationDays(), plan.getPlanType(), plan.getBenefits(), plan.isActive(),
            plan.getCreatedAt(), plan.getUpdatedAt());
    }

    private SubscriptionResponse subscriptionResponse(Subscription subscription) {
        return new SubscriptionResponse(subscription.getId(), subscription.getUserId(), planResponse(subscription.getPlan()),
            subscription.getStatus().name(), subscription.getStartedAt(), subscription.getEndsAt(),
            subscription.getCancelledAt(), subscription.getUpdatedAt());
    }

    private PaymentResponse paymentResponse(SimulatedPayment payment) {
        return new PaymentResponse(payment.getId(), payment.getReference(), payment.getSubscription().getId(),
            payment.getAmount(), payment.getCurrency(), payment.getProvider(), payment.getPhoneMasked(),
            payment.getStatus(), payment.getScenario(), payment.getResultMessage(), payment.getCreatedAt());
    }
}

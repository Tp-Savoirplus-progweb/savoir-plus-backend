package cm.savoirplus.billing.controller;

import cm.savoirplus.billing.dto.BillingDtos.*;
import cm.savoirplus.billing.security.BillingPrincipal;
import cm.savoirplus.billing.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {
    private final BillingService service;

    public BillingController(BillingService service) { this.service = service; }

    @GetMapping("/plans")
    public PageResponse<PlanResponse> plans(@RequestParam(defaultValue="0") int page,
                                            @RequestParam(defaultValue="20") int size) {
        return service.plans(page, Math.min(size, 100));
    }

    @GetMapping("/plans/{id}")
    public PlanResponse plan(@PathVariable Integer id) { return service.plan(id); }

    @PostMapping("/plans")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse createPlan(@Valid @RequestBody PlanRequest request) { return service.createPlan(request); }

    @PutMapping("/plans/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanResponse updatePlan(@PathVariable Integer id, @Valid @RequestBody PlanRequest request) {
        return service.updatePlan(id, request);
    }

    @PatchMapping("/plans/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanResponse planStatus(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        Boolean active = body.get("active");
        if (active == null) throw new cm.savoirplus.billing.BadRequestException("active est obligatoire");
        return service.setPlanStatus(id, active);
    }

    @PostMapping("/subscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(@AuthenticationPrincipal BillingPrincipal principal,
                                         @Valid @RequestBody SubscriptionRequest request) {
        return service.subscribe(principal.userId(), request);
    }

    @GetMapping("/subscriptions/me")
    public java.util.List<SubscriptionResponse> history(@AuthenticationPrincipal BillingPrincipal principal) {
        return service.history(principal.userId());
    }

    @GetMapping("/subscriptions/me/current")
    public SubscriptionResponse current(@AuthenticationPrincipal BillingPrincipal principal) {
        return service.current(principal.userId());
    }

    @GetMapping("/subscriptions/{id}")
    public SubscriptionResponse subscription(@AuthenticationPrincipal BillingPrincipal principal, @PathVariable Integer id) {
        return service.findOwned(principal.userId(), id);
    }

    @PostMapping("/subscriptions/{id}/cancel")
    public SubscriptionResponse cancel(@AuthenticationPrincipal BillingPrincipal principal, @PathVariable Integer id) {
        return service.cancel(principal.userId(), id);
    }

    @PostMapping("/payments/simulate")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse simulate(@AuthenticationPrincipal BillingPrincipal principal,
                                    @Valid @RequestBody PaymentRequest request) {
        return service.simulate(principal.userId(), request);
    }

    @GetMapping("/payments/me")
    public java.util.List<PaymentResponse> payments(@AuthenticationPrincipal BillingPrincipal principal) {
        return service.payments(principal.userId());
    }

    @GetMapping("/payments/{reference}")
    public PaymentResponse payment(@AuthenticationPrincipal BillingPrincipal principal, @PathVariable String reference) {
        return service.paymentReference(principal.userId(), reference);
    }

    @GetMapping("/admin/subscriptions")
    public PageResponse<SubscriptionResponse> adminSubscriptions(@RequestParam(defaultValue="0") int page,
                                                                  @RequestParam(defaultValue="20") int size) {
        return service.adminSubscriptions(page, Math.min(size, 100));
    }

    @GetMapping("/admin/payments")
    public PageResponse<PaymentResponse> adminPayments(@RequestParam(defaultValue="0") int page,
                                                        @RequestParam(defaultValue="20") int size) {
        return service.adminPayments(page, Math.min(size, 100));
    }

    @GetMapping("/admin/statistics")
    public StatisticsResponse statistics() { return service.statistics(); }
}

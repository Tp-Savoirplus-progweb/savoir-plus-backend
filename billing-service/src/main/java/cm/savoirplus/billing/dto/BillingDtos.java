package cm.savoirplus.billing.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public class BillingDtos {
    public record PlanRequest(
        @NotBlank @Size(max=20) String code,
        @NotBlank @Size(max=80) String name,
        String description,
        @NotNull @Min(0) Integer priceFcfa,
        @Size(max=3) String currency,
        @NotNull @Min(1) Integer durationDays,
        @NotBlank @Size(max=20) String planType,
        String benefits,
        boolean active
    ) {}

    public record PlanResponse(Integer id, String code, String name, String description, Integer priceFcfa,
                               String currency, Integer durationDays, String planType, String benefits,
                               boolean active, Instant createdAt, Instant updatedAt) {}

    public record SubscriptionRequest(@NotNull Integer planId) {}

    public record SubscriptionResponse(Integer id, Integer userId, PlanResponse plan, String status,
                                       Instant startedAt, Instant endsAt, Instant cancelledAt,
                                       Instant updatedAt) {}

    public record PaymentRequest(
        @NotNull Integer subscriptionId,
        @NotBlank @Pattern(regexp="(?i)MTN_MOMO|MTN MoMo|ORANGE_MONEY|Orange Money") String provider,
        @NotBlank @Pattern(regexp="[0-9]{9,15}") String phone,
        @Pattern(regexp="(?i)SUCCESS|FAILED|PENDING") String scenario
    ) {}

    public record PaymentResponse(Integer id, String reference, Integer subscriptionId, Integer amount,
                                  String currency, String provider, String phoneMasked, String status,
                                  String scenario, String resultMessage, Instant createdAt) {}

    public record StatisticsResponse(long activeSubscriptions, long cancelledSubscriptions,
                                     long expiredSubscriptions, long failedSubscriptions,
                                     long pendingSubscriptions, long successfulPayments,
                                     long failedPayments) {}

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

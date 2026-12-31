package cm.savoirplus.billing.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;

public class NotificationDtos {
    public record NotificationResponse(Long id, Integer lessonId, String type, Instant createdAt,
                                       boolean read, Instant readAt) {}

    public record NewLessonRequest(@NotNull @Min(1) Integer lessonId, @NotNull @Min(1) Integer classId) {}

    public record CreatedResponse(int created) {}

    public record UnreadCountResponse(long count) {}
}

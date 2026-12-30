package cm.savoirplus.learning.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.OffsetDateTime;

public final class ProgressDtos {

    private ProgressDtos() {
    }

    public record PositionRequest(
            @NotNull(message = "chapterId est requis")
            @Positive(message = "chapterId doit être positif")
            Integer chapterId,

            @NotNull(message = "lastPositionSeconds est requis")
            @PositiveOrZero(message = "lastPositionSeconds doit être positif ou nul")
            Integer lastPositionSeconds
    ) {
    }

    public record PositionResponse(
            Integer lessonId,
            Integer chapterId,
            int lastPositionSeconds,
            boolean completed,
            OffsetDateTime lastViewedAt
    ) {
    }
}

package cm.savoirplus.learning.dto;

import java.time.OffsetDateTime;

public final class WatchLaterDtos {

    private WatchLaterDtos() {
    }

    public record WatchLaterResponse(
            Integer lessonId,
            OffsetDateTime addedAt
    ) {
    }
}

package cm.savoirplus.learning.dto;

public final class LikeDtos {

    private LikeDtos() {
    }

    public record LikeResponse(
            Integer lessonId,
            boolean liked,
            long likeCount
    ) {
    }
}

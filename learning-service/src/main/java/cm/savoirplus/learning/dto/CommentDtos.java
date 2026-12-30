package cm.savoirplus.learning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public final class CommentDtos {

    private CommentDtos() {
    }

    public record CommentRequest(
            @NotBlank(message = "Le commentaire ne peut pas être vide")
            @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
            String body
    ) {
    }

    public record CommentResponse(
            Integer id,
            Integer lessonId,
            Integer userId,
            String body,
            OffsetDateTime createdAt
    ) {
    }
}

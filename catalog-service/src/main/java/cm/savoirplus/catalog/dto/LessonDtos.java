package cm.savoirplus.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public final class LessonDtos {

    private LessonDtos() {
    }

    public record LessonRequest(
            @NotNull Integer chapterId,
            @NotBlank @Size(max = 160) String title,
            String description,
            @Min(0) Integer durationSeconds,
            @Size(max = 255) String videoPath,
            @Size(max = 255) String thumbnailPath,
            @Size(max = 255) String thumbnailSmallPath,
            Boolean isPremium,
            @Pattern(regexp = "brouillon|publiee", message = "Statut invalide (brouillon ou publiee)")
            String status,
            Integer position,
            Integer createdBy
    ) {
    }

    public record LessonStatusRequest(
            @NotBlank
            @Pattern(regexp = "brouillon|publiee", message = "Statut invalide (brouillon ou publiee)")
            String status
    ) {
    }

    public record LessonResponse(
            Integer id,
            Integer chapterId,
            String chapterTitle,
            Integer classId,
            String className,
            Integer subjectId,
            String subjectName,
            String subjectColorHex,
            String title,
            String description,
            Integer durationSeconds,
            String videoPath,
            String thumbnailPath,
            String thumbnailSmallPath,
            Boolean isPremium,
            String status,
            Integer position,
            Long viewCount,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            OffsetDateTime publishedAt
    ) {
    }

    public record ViewCountResponse(
            Integer lessonId,
            Long viewCount
    ) {
    }
}


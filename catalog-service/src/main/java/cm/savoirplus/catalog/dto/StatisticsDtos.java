package cm.savoirplus.catalog.dto;

import java.util.List;

public final class StatisticsDtos {

    private StatisticsDtos() {
    }

    public record PopularLesson(
            Integer id,
            String title,
            String className,
            String subjectName,
            String subjectColorHex,
            Long viewCount
    ) {
    }

    public record LessonStatisticsResponse(
            long publishedLessons,
            long draftLessons,
            long totalViews,
            List<PopularLesson> popularLessons
    ) {
    }
}

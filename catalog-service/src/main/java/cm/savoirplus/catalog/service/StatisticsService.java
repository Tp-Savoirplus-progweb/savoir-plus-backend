package cm.savoirplus.catalog.service;

import cm.savoirplus.catalog.dto.StatisticsDtos.LessonStatisticsResponse;
import cm.savoirplus.catalog.repository.LessonRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final LessonRepository lessonRepository;

    public StatisticsService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public LessonStatisticsResponse lessonStatistics() {
        return new LessonStatisticsResponse(
                lessonRepository.countByStatus("publiee"),
                lessonRepository.countByStatus("brouillon"),
                lessonRepository.sumViewCount(),
                // Première page de 3 résultats : la base ne renvoie que 3 leçons.
                lessonRepository.findPopular(PageRequest.of(0, 3)));
    }
}

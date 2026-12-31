package cm.savoirplus.catalog.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import cm.savoirplus.catalog.dto.StatisticsDtos.*;
import cm.savoirplus.catalog.repository.LessonRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock private LessonRepository lessonRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    @Test
    void returnsTheFourValues() {
        PopularLesson lesson = new PopularLesson(1, "Pythagore", "3e", "Mathématiques", "#2A5CAA", 40L);
        when(lessonRepository.countByStatus("publiee")).thenReturn(5L);
        when(lessonRepository.countByStatus("brouillon")).thenReturn(2L);
        when(lessonRepository.sumViewCount()).thenReturn(100L);
        when(lessonRepository.findPopular(PageRequest.of(0, 3))).thenReturn(List.of(lesson));

        LessonStatisticsResponse result = statisticsService.lessonStatistics();

        assertEquals(5, result.publishedLessons());
        assertEquals(2, result.draftLessons());
        assertEquals(100, result.totalViews());
        assertEquals(List.of(lesson), result.popularLessons());
    }

    @Test
    void noLessonGivesZeros() {
        // Sans réponse préparée, Mockito renvoie 0 et une liste vide.
        LessonStatisticsResponse result = statisticsService.lessonStatistics();

        assertEquals(0, result.publishedLessons());
        assertEquals(0, result.draftLessons());
        assertEquals(0, result.totalViews());
        assertTrue(result.popularLessons().isEmpty());
    }
}

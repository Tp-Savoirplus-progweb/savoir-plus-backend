package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.dto.StatisticsDtos.LessonStatisticsResponse;
import cm.savoirplus.catalog.service.StatisticsService;
import org.springframework.web.bind.annotation.*;

/** Route réservée aux admins (voir SecurityConfig). */
@RestController
@RequestMapping("/api/catalogue/admin/statistiques")
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    public AdminStatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public LessonStatisticsResponse statistics() {
        return statisticsService.lessonStatistics();
    }
}

package cm.savoirplus.auth.controller;

import cm.savoirplus.auth.dto.AdminStatisticsDto;
import cm.savoirplus.auth.service.AdminStatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Route réservée aux admins (voir SecurityConfig). */
@RestController
@RequestMapping("/auth/admin/statistics")
public class AdminStatisticsController {

    private final AdminStatisticsService adminStatisticsService;

    public AdminStatisticsController(AdminStatisticsService adminStatisticsService) {
        this.adminStatisticsService = adminStatisticsService;
    }

    /** GET /auth/admin/statistics — chiffres sur les élèves. */
    @GetMapping
    public ResponseEntity<AdminStatisticsDto> statistics() {
        return ResponseEntity.ok(adminStatisticsService.getStatistics());
    }
}

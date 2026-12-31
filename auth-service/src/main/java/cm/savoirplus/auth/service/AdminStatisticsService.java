package cm.savoirplus.auth.service;

import cm.savoirplus.auth.dto.AdminStatisticsDto;
import cm.savoirplus.auth.dto.AdminUserDto;
import cm.savoirplus.auth.repository.AppUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;

/**
 * Statistiques des élèves : total, nouveaux de la semaine, derniers inscrits.
 * La base de données fait les calculs : on ne charge pas tous les élèves.
 */
@Service
public class AdminStatisticsService {

    private static final ZoneId CAMEROUN = ZoneId.of("Africa/Douala");

    private final AppUserRepository users;
    private final Clock clock;

    public AdminStatisticsService(AppUserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    public AdminStatisticsDto getStatistics() {
        return new AdminStatisticsDto(
                users.countByRole("eleve"),
                users.countByRoleAndCreatedAtGreaterThanEqual("eleve", debutDeSemaine()),
                users.findTop4ByRoleOrderByCreatedAtDescIdDesc("eleve").stream().map(AdminUserDto::from).toList());
    }

    /** Minuit (heure du Cameroun), il y a 6 jours : avec aujourd'hui, cela fait 7 jours. */
    private OffsetDateTime debutDeSemaine() {
        LocalDate aujourdhui = LocalDate.now(clock.withZone(CAMEROUN));
        return aujourdhui.minusDays(6).atStartOfDay(CAMEROUN).toOffsetDateTime();
    }
}

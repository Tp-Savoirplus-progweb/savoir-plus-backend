package cm.savoirplus.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.savoirplus.auth.dto.AdminStatisticsDto;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.repository.AppUserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests sans base de données, avec une horloge arrêtée. */
@ExtendWith(MockitoExtension.class)
class AdminStatisticsServiceTest {

    @Mock
    private AppUserRepository users;

    private AdminStatisticsService service;

    @BeforeEach
    void setUp() {
        // 31 décembre à 23 h 30 en UTC : au Cameroun, on est déjà le 1er janvier à 0 h 30.
        Clock clock = Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneOffset.UTC);
        service = new AdminStatisticsService(users, clock);
    }

    private AppUser eleve(int id, String nom) {
        AppUser user = new AppUser();
        user.setId(id);
        user.setFullName(nom);
        return user;
    }

    @Test
    void renvoieLesTroisValeurs() {
        when(users.countByRole("eleve")).thenReturn(12L);
        when(users.countByRoleAndCreatedAtGreaterThanEqual(eq("eleve"), any())).thenReturn(3L);
        when(users.findTop4ByRoleOrderByCreatedAtDescIdDesc("eleve"))
                .thenReturn(List.of(eleve(2, "Brice"), eleve(1, "Amina")));

        AdminStatisticsDto stats = service.getStatistics();

        assertEquals(12, stats.totalStudents());
        assertEquals(3, stats.newStudentsThisWeek());
        assertEquals(List.of(2, 1), stats.latestStudents().stream().map(u -> u.id()).toList());
    }

    @Test
    void laSemaineCommenceAMinuitAuCameroun() {
        ArgumentCaptor<OffsetDateTime> debut = ArgumentCaptor.forClass(OffsetDateTime.class);

        service.getStatistics();

        verify(users).countByRoleAndCreatedAtGreaterThanEqual(eq("eleve"), debut.capture());
        // Du 26 décembre à minuit (heure de Douala, UTC+1) jusqu'au 1er janvier : 7 jours.
        assertEquals(OffsetDateTime.parse("2026-12-26T00:00:00+01:00"), debut.getValue());
    }

    @Test
    void aucunEleve() {
        // Sans réponse préparée, Mockito renvoie 0 et une liste vide.
        AdminStatisticsDto stats = service.getStatistics();

        assertEquals(0, stats.totalStudents());
        assertEquals(0, stats.newStudentsThisWeek());
        assertTrue(stats.latestStudents().isEmpty());
    }
}

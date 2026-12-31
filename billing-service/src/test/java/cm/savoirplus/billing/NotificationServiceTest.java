package cm.savoirplus.billing;

import cm.savoirplus.billing.client.AuthClient;
import cm.savoirplus.billing.dto.NotificationDtos;
import cm.savoirplus.billing.model.Notification;
import cm.savoirplus.billing.repository.NotificationRepository;
import cm.savoirplus.billing.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

/** Tests des règles : la base et auth-service sont simulés. */
class NotificationServiceTest {
    NotificationRepository repository;
    AuthClient authClient;
    NotificationService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(NotificationRepository.class);
        authClient = Mockito.mock(AuthClient.class);
        service = new NotificationService(repository, authClient);
    }

    @Test
    void listIsLimitedAndSortedNewestFirst() {
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        Mockito.when(repository.findByUserId(eq(10), pageable.capture()))
            .thenReturn(new PageImpl<>(List.of(notification(1L, 10))));

        var result = service.list(10, -1, 500);

        assertEquals(1, result.content().size());
        assertFalse(result.content().get(0).read());
        assertEquals(0, pageable.getValue().getPageNumber());
        assertEquals(50, pageable.getValue().getPageSize());
        assertTrue(pageable.getValue().getSort().getOrderFor("createdAt").isDescending());
    }

    @Test
    void readingMarksTheNotification() {
        Notification notification = notification(1L, 10);
        Mockito.when(repository.findByIdAndUserId(1L, 10)).thenReturn(Optional.of(notification));

        var result = service.markRead(10, 1L);

        assertTrue(result.read());
        assertNotNull(notification.getReadAt());
        Mockito.verify(repository).save(notification);
    }

    @Test
    void anotherStudentsNotificationIsNotFound() {
        Mockito.when(repository.findByIdAndUserId(1L, 11)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.markRead(11, 1L));
        Mockito.verify(repository, Mockito.never()).save(any());
    }

    @Test
    void createsOnlyTheMissingNotifications() {
        Mockito.when(authClient.activeStudentIds(2, "Bearer x")).thenReturn(new LinkedHashSet<>(List.of(10, 11)));
        // L'élève 10 a déjà sa notification pour cette leçon.
        Mockito.when(repository.existsByUserIdAndLessonIdAndType(10, 1, Notification.NOUVELLE_LECON))
            .thenReturn(true);

        var result = service.notifyNewLesson(new NotificationDtos.NewLessonRequest(1, 2), "Bearer x");

        assertEquals(1, result.created());
    }

    @Test
    void secondCallCreatesNothing() {
        Mockito.when(authClient.activeStudentIds(2, "Bearer x")).thenReturn(Set.of(10));
        Mockito.when(repository.existsByUserIdAndLessonIdAndType(10, 1, Notification.NOUVELLE_LECON))
            .thenReturn(false, true); // absente au premier appel, présente au second
        var request = new NotificationDtos.NewLessonRequest(1, 2);

        assertEquals(1, service.notifyNewLesson(request, "Bearer x").created());
        assertEquals(0, service.notifyNewLesson(request, "Bearer x").created());
    }

    @Test
    void nothingIsSavedWhenAuthServiceIsDown() {
        Mockito.when(authClient.activeStudentIds(2, "Bearer x"))
            .thenThrow(new AuthServiceUnavailableException("panne"));

        assertThrows(AuthServiceUnavailableException.class,
            () -> service.notifyNewLesson(new NotificationDtos.NewLessonRequest(1, 2), "Bearer x"));
        Mockito.verify(repository, Mockito.never()).saveAll(any());
    }

    private Notification notification(Long id, Integer userId) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setUserId(userId);
        notification.setLessonId(1);
        return notification;
    }
}

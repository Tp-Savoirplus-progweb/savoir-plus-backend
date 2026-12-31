package cm.savoirplus.billing.service;

import cm.savoirplus.billing.NotFoundException;
import cm.savoirplus.billing.client.AuthClient;
import cm.savoirplus.billing.dto.BillingDtos.PageResponse;
import cm.savoirplus.billing.dto.NotificationDtos.*;
import cm.savoirplus.billing.model.Notification;
import cm.savoirplus.billing.repository.NotificationRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private static final int MAX_SIZE = 50;

    private final NotificationRepository notifications;
    private final AuthClient authClient;

    public NotificationService(NotificationRepository notifications, AuthClient authClient) {
        this.notifications = notifications;
        this.authClient = authClient;
    }

    public PageResponse<NotificationResponse> list(Integer userId, int page, int size) {
        // On corrige les valeurs impossibles : page négative, taille nulle ou trop grande.
        PageRequest request = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_SIZE),
            Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Notification> result = notifications.findByUserId(userId, request);
        return new PageResponse<>(result.getContent().stream().map(this::response).toList(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public UnreadCountResponse unreadCount(Integer userId) {
        return new UnreadCountResponse(notifications.countByUserIdAndReadAtIsNull(userId));
    }

    public NotificationResponse markRead(Integer userId, Long id) {
        Notification notification = notifications.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new NotFoundException("Notification introuvable"));
        if (notification.getReadAt() == null) { // on garde la date de la première lecture
            notification.setReadAt(Instant.now());
            notifications.save(notification);
        }
        return response(notification);
    }

    @Transactional
    public void markAllRead(Integer userId) {
        notifications.markAllRead(userId, Instant.now());
    }

    public CreatedResponse notifyNewLesson(NewLessonRequest request, String authorization) {
        // Toutes les pages sont lues AVANT d'écrire : en cas de panne, rien n'est créé à moitié.
        List<Notification> nouvelles = authClient.activeStudentIds(request.classId(), authorization).stream()
            .filter(userId -> !notifications.existsByUserIdAndLessonIdAndType(
                userId, request.lessonId(), Notification.NOUVELLE_LECON))
            .map(userId -> {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setLessonId(request.lessonId());
                return notification;
            })
            .toList();
        notifications.saveAll(nouvelles);
        return new CreatedResponse(nouvelles.size());
    }

    private NotificationResponse response(Notification n) {
        return new NotificationResponse(n.getId(), n.getLessonId(), n.getType(), n.getCreatedAt(),
            n.getReadAt() != null, n.getReadAt());
    }
}

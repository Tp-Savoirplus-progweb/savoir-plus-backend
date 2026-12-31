package cm.savoirplus.billing.controller;

import cm.savoirplus.billing.AuthServiceUnavailableException;
import cm.savoirplus.billing.dto.BillingDtos.PageResponse;
import cm.savoirplus.billing.dto.NotificationDtos.*;
import cm.savoirplus.billing.security.BillingPrincipal;
import cm.savoirplus.billing.service.NotificationService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/billing")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    // principal vient du jeton : un élève ne peut pas demander les notifications d'un autre.
    @GetMapping("/notifications")
    public PageResponse<NotificationResponse> list(@AuthenticationPrincipal BillingPrincipal principal,
                                                   @RequestParam(defaultValue="0") int page,
                                                   @RequestParam(defaultValue="20") int size) {
        return service.list(principal.userId(), page, size);
    }

    @GetMapping("/notifications/unread-count")
    public UnreadCountResponse unreadCount(@AuthenticationPrincipal BillingPrincipal principal) {
        return service.unreadCount(principal.userId());
    }

    @PatchMapping("/notifications/{id}/read")
    public NotificationResponse read(@AuthenticationPrincipal BillingPrincipal principal, @PathVariable Long id) {
        return service.markRead(principal.userId(), id);
    }

    @PatchMapping("/notifications/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(@AuthenticationPrincipal BillingPrincipal principal) {
        service.markAllRead(principal.userId());
    }

    @PostMapping("/admin/notifications/new-lesson")
    @PreAuthorize("hasRole('ADMIN')")
    public CreatedResponse newLesson(@Valid @RequestBody NewLessonRequest request,
                                     @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return service.notifyNewLesson(request, authorization);
    }

    // Placé ici pour ne pas modifier GlobalExceptionHandler.
    @ExceptionHandler(AuthServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> authDown(AuthServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("message", ex.getMessage()));
    }
}

package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.dto.LessonDtos.*;
import cm.savoirplus.catalog.service.LessonService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalogue/lecons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public List<LessonResponse> listLessons(
            @RequestParam(required = false) Integer chapitreId,
            @RequestParam(required = false) Integer classeId,
            @RequestParam(required = false) Integer matiereId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Boolean isPremium,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean admin,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        boolean isAdmin = admin || "admin".equalsIgnoreCase(userRole);
        return lessonService.listLessons(chapitreId, classeId, matiereId, statut, isPremium, q, isAdmin);
    }

    @GetMapping("/{id}")
    public LessonResponse getLesson(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "false") boolean admin,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        boolean isAdmin = admin || "admin".equalsIgnoreCase(userRole);
        return lessonService.getLesson(id, isAdmin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponse createLesson(@Valid @RequestBody LessonRequest req) {
        return lessonService.createLesson(req);
    }

    @PutMapping("/{id}")
    public LessonResponse updateLesson(@PathVariable Integer id, @Valid @RequestBody LessonRequest req) {
        return lessonService.updateLesson(id, req);
    }

    @PatchMapping("/{id}/statut")
    public LessonResponse updateStatus(
            @PathVariable Integer id,
            @Valid @RequestBody LessonStatusRequest req) {
        return lessonService.updateLessonStatus(id, req.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Integer id) {
        lessonService.deleteLesson(id);
    }

    @PostMapping("/{id}/vues")
    public ViewCountResponse incrementViews(@PathVariable Integer id) {
        return lessonService.incrementViews(id);
    }
}


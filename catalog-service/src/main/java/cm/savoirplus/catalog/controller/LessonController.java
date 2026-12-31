package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.dto.LessonDtos.*;
import cm.savoirplus.catalog.service.LessonService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public List<LessonResponse> listLessons(
            @RequestParam(required = false) Integer chapterId,
            @RequestParam(required = false) Integer classId,
            @RequestParam(required = false) Integer subjectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isPremium,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean admin) {
        return lessonService.listLessons(chapterId, classId, subjectId, status, isPremium, q, showDrafts(admin));
    }

    @GetMapping("/{id}")
    public LessonResponse getLesson(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "false") boolean admin) {
        return lessonService.getLesson(id, showDrafts(admin));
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

    @PatchMapping("/{id}/status")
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

    @PostMapping("/{id}/views")
    public ViewCountResponse incrementViews(@PathVariable Integer id) {
        return lessonService.incrementViews(id);
    }

    /** Les brouillons : seulement si on les demande ET si le jeton vérifié est celui d'un admin. */
    private boolean showDrafts(boolean requested) {
        Authentication user = SecurityContextHolder.getContext().getAuthentication();
        return requested && user != null && user.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}


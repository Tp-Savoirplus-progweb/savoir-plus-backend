package cm.savoirplus.learning.controller;

import cm.savoirplus.learning.dto.ProgressDtos;
import cm.savoirplus.learning.dto.ProgressDtos.PositionResponse;
import cm.savoirplus.learning.service.LessonProgressService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/learning/lessons/{lessonId}/progress")
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;

    public LessonProgressController(LessonProgressService lessonProgressService) {
        this.lessonProgressService = lessonProgressService;
    }

    @GetMapping
    public PositionResponse getPosition(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @AuthenticationPrincipal Integer userId) {
        return lessonProgressService.getPosition(userId, lessonId);
    }

    @PutMapping
    public PositionResponse savePosition(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @AuthenticationPrincipal Integer userId,
            @Valid @RequestBody ProgressDtos.PositionRequest request) {
        return lessonProgressService.savePosition(
                userId, lessonId,
                request.chapterId(), request.lastPositionSeconds());
    }
}

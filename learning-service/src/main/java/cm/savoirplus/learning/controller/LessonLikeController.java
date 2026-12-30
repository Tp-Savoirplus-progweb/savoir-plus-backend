package cm.savoirplus.learning.controller;

import cm.savoirplus.learning.dto.LikeDtos.LikeResponse;
import cm.savoirplus.learning.service.LessonLikeService;
import cm.savoirplus.learning.web.CurrentUserHeader;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/learning/lessons/{lessonId}/likes")
public class LessonLikeController {

    private final LessonLikeService lessonLikeService;

    public LessonLikeController(LessonLikeService lessonLikeService) {
        this.lessonLikeService = lessonLikeService;
    }

    @GetMapping
    public LikeResponse getStatus(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        return lessonLikeService.getStatus(CurrentUserHeader.optional(userId), lessonId);
    }

    @PutMapping
    public LikeResponse like(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        return lessonLikeService.like(CurrentUserHeader.require(userId), lessonId);
    }

    @DeleteMapping
    public LikeResponse unlike(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @RequestHeader(value = "X-User-Id", required = false) Integer userId) {
        return lessonLikeService.unlike(CurrentUserHeader.require(userId), lessonId);
    }
}

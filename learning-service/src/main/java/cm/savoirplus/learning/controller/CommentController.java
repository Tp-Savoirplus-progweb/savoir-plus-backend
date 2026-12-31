package cm.savoirplus.learning.controller;

import cm.savoirplus.learning.dto.CommentDtos;
import cm.savoirplus.learning.dto.CommentDtos.CommentResponse;
import cm.savoirplus.learning.service.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/learning/lessons/{lessonId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentResponse> list(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId) {
        return commentService.listVisible(lessonId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @AuthenticationPrincipal Integer userId,
            @Valid @RequestBody CommentDtos.CommentRequest request) {
        return commentService.create(userId, lessonId, request.body());
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOwn(
            @PathVariable @Positive(message = "lessonId doit être positif") Integer lessonId,
            @PathVariable @Positive(message = "commentId doit être positif") Integer commentId,
            @AuthenticationPrincipal Integer userId) {
        commentService.deleteOwn(userId, lessonId, commentId);
    }
}

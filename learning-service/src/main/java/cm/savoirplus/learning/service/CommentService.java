package cm.savoirplus.learning.service;

import cm.savoirplus.learning.dto.CommentDtos.CommentResponse;
import cm.savoirplus.learning.entity.Comment;
import cm.savoirplus.learning.exception.ForbiddenException;
import cm.savoirplus.learning.exception.ResourceNotFoundException;
import cm.savoirplus.learning.repository.CommentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommentService {

    private static final String PUBLIE = "publie";
    private static final String SUPPRIME = "supprime";

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> listVisible(Integer lessonId) {
        return commentRepository.findByLessonIdAndStatusOrderByCreatedAtAsc(lessonId, PUBLIE).stream()
                .map(this::toResponse)
                .toList();
    }

    public CommentResponse create(Integer userId, Integer lessonId, String body) {
        Comment comment = new Comment(userId, lessonId, body.trim());
        return toResponse(commentRepository.saveAndFlush(comment));
    }

    public void deleteOwn(Integer userId, Integer lessonId, Integer commentId) {
        Comment comment = commentRepository.findByIdAndLessonIdAndStatus(commentId, lessonId, PUBLIE)
                .orElseThrow(() -> new ResourceNotFoundException("Commentaire introuvable"));
        if (!userId.equals(comment.getUserId())) {
            throw new ForbiddenException("Seul l'auteur peut supprimer ce commentaire");
        }
        comment.setStatus(SUPPRIME);
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getLessonId(),
                comment.getUserId(),
                comment.getBody(),
                comment.getCreatedAt()
        );
    }
}

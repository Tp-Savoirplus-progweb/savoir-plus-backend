package cm.savoirplus.learning.repository;

import cm.savoirplus.learning.entity.Comment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    List<Comment> findByLessonIdAndStatusOrderByCreatedAtAsc(Integer lessonId, String status);

    Optional<Comment> findByIdAndLessonIdAndStatus(Integer id, Integer lessonId, String status);
}

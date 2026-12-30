package cm.savoirplus.learning.service;

import cm.savoirplus.learning.dto.LikeDtos.LikeResponse;
import cm.savoirplus.learning.entity.LessonLikeId;
import cm.savoirplus.learning.repository.LessonLikeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LessonLikeService {

    private final LessonLikeRepository lessonLikeRepository;

    public LessonLikeService(LessonLikeRepository lessonLikeRepository) {
        this.lessonLikeRepository = lessonLikeRepository;
    }

    public LikeResponse like(Integer userId, Integer lessonId) {
        lessonLikeRepository.insertIgnore(userId, lessonId);
        return buildStatus(userId, lessonId);
    }

    public LikeResponse unlike(Integer userId, Integer lessonId) {
        lessonLikeRepository.deleteByUserAndLesson(userId, lessonId);
        return buildStatus(userId, lessonId);
    }

    @Transactional(readOnly = true)
    public LikeResponse getStatus(Integer userId, Integer lessonId) {
        return buildStatus(userId, lessonId);
    }

    private LikeResponse buildStatus(Integer userId, Integer lessonId) {
        long likeCount = lessonLikeRepository.countByLessonId(lessonId);
        boolean liked = userId != null && lessonLikeRepository.existsById(new LessonLikeId(userId, lessonId));
        return new LikeResponse(lessonId, liked, likeCount);
    }
}

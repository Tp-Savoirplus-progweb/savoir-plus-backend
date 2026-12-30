package cm.savoirplus.learning.service;

import cm.savoirplus.learning.dto.ProgressDtos.PositionResponse;
import cm.savoirplus.learning.entity.LessonProgress;
import cm.savoirplus.learning.entity.LessonProgressId;
import cm.savoirplus.learning.repository.LessonProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LessonProgressService {

    private final LessonProgressRepository lessonProgressRepository;

    public LessonProgressService(LessonProgressRepository lessonProgressRepository) {
        this.lessonProgressRepository = lessonProgressRepository;
    }

    @Transactional(readOnly = true)
    public PositionResponse getPosition(Integer userId, Integer lessonId) {
        return lessonProgressRepository.findById(new LessonProgressId(userId, lessonId))
                .map(this::toResponse)
                .orElseGet(() -> new PositionResponse(lessonId, null, 0, false, null));
    }

    public PositionResponse savePosition(Integer userId, Integer lessonId, Integer chapterId,
                                         Integer lastPositionSeconds) {
        if (lessonProgressRepository.insertIgnore(userId, lessonId, chapterId, lastPositionSeconds) == 0) {
            lessonProgressRepository.updatePosition(userId, lessonId, chapterId, lastPositionSeconds);
        }
        LessonProgress progress = lessonProgressRepository.findById(new LessonProgressId(userId, lessonId))
                .orElseThrow();
        return toResponse(progress);
    }

    private PositionResponse toResponse(LessonProgress progress) {
        return new PositionResponse(
                progress.getId().getLessonId(),
                progress.getChapterId(),
                progress.getLastPositionSeconds(),
                progress.isCompleted(),
                progress.getLastViewedAt()
        );
    }
}

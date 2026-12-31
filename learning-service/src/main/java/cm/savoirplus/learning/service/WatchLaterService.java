package cm.savoirplus.learning.service;

import cm.savoirplus.learning.dto.WatchLaterDtos.WatchLaterResponse;
import cm.savoirplus.learning.entity.WatchLater;
import cm.savoirplus.learning.entity.WatchLaterId;
import cm.savoirplus.learning.exception.ResourceNotFoundException;
import cm.savoirplus.learning.repository.WatchLaterRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WatchLaterService {

    private final WatchLaterRepository watchLaterRepository;

    public WatchLaterService(WatchLaterRepository watchLaterRepository) {
        this.watchLaterRepository = watchLaterRepository;
    }

    @Transactional(readOnly = true)
    public List<WatchLaterResponse> list(Integer userId) {
        return watchLaterRepository.findByIdUserIdOrderByAddedAtDesc(userId).stream()
                .map(item -> new WatchLaterResponse(item.getId().getLessonId(), item.getAddedAt()))
                .toList();
    }

    public WatchLaterResponse add(Integer userId, Integer lessonId) {
        watchLaterRepository.insertIgnore(userId, lessonId);
        WatchLater saved = watchLaterRepository.findById(new WatchLaterId(userId, lessonId))
                .orElseThrow(() -> new ResourceNotFoundException("Enregistrement introuvable"));
        return new WatchLaterResponse(lessonId, saved.getAddedAt());
    }

    public void remove(Integer userId, Integer lessonId) {
        watchLaterRepository.deleteByUserAndLesson(userId, lessonId);
    }
}

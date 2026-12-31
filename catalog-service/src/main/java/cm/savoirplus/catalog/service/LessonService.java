package cm.savoirplus.catalog.service;

import cm.savoirplus.catalog.dto.LessonDtos.*;
import cm.savoirplus.catalog.entity.Chapter;
import cm.savoirplus.catalog.entity.Lesson;
import cm.savoirplus.catalog.entity.SchoolClass;
import cm.savoirplus.catalog.entity.Subject;
import cm.savoirplus.catalog.exception.BadRequestException;
import cm.savoirplus.catalog.exception.ResourceNotFoundException;
import cm.savoirplus.catalog.notification.LessonPublished;
import cm.savoirplus.catalog.repository.LessonRepository;
import cm.savoirplus.catalog.repository.SchoolClassRepository;
import cm.savoirplus.catalog.repository.SubjectRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LessonService {

    private final LessonRepository lessonRepository;
    private final TaxonomyService taxonomyService;
    private final SchoolClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final ApplicationEventPublisher events;

    public LessonService(
            LessonRepository lessonRepository,
            TaxonomyService taxonomyService,
            SchoolClassRepository classRepository,
            SubjectRepository subjectRepository,
            ApplicationEventPublisher events) {
        this.lessonRepository = lessonRepository;
        this.taxonomyService = taxonomyService;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<LessonResponse> listLessons(
            Integer chapterId,
            Integer classId,
            Integer subjectId,
            String status,
            Boolean isPremium,
            String query,
            boolean isAdmin) {

        List<Lesson> lessons = chapterId != null
                ? lessonRepository.findByChapterIdOrderByPositionAscIdAsc(chapterId)
                : lessonRepository.findAllByOrderByCreatedAtDescIdDesc();

        String normalizedQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";

        return lessons.stream()
                .filter(l -> isAdmin || "publiee".equals(l.getStatus()))
                .filter(l -> status == null || status.isBlank() || l.getStatus().equalsIgnoreCase(status))
                .filter(l -> classId == null || l.getChapter().getClassId().equals(classId))
                .filter(l -> subjectId == null || l.getChapter().getSubjectId().equals(subjectId))
                .filter(l -> isPremium == null || l.getIsPremium().equals(isPremium))
                .filter(l -> normalizedQuery.isEmpty()
                        || l.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || (l.getDescription() != null
                                && l.getDescription().toLowerCase(Locale.ROOT).contains(normalizedQuery)))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LessonResponse getLesson(Integer id, boolean isAdmin) {
        Lesson lesson = findLesson(id);
        if (!isAdmin && !"publiee".equals(lesson.getStatus())) {
            throw new ResourceNotFoundException("Leçon introuvable : " + id);
        }
        return toResponse(lesson);
    }

    public LessonResponse createLesson(LessonRequest req) {
        Chapter chapter = taxonomyService.findChapter(req.chapterId());
        String status = req.status() != null ? req.status() : "brouillon";
        String videoPath = trimOrNull(req.videoPath());

        validatePublishRequirements(status, videoPath);

        Lesson lesson = new Lesson();
        lesson.setChapter(chapter);
        lesson.setTitle(req.title().trim());
        lesson.setDescription(trimOrNull(req.description()));
        lesson.setDurationSeconds(req.durationSeconds() != null ? req.durationSeconds() : 0);
        lesson.setVideoPath(videoPath);
        lesson.setThumbnailPath(trimOrNull(req.thumbnailPath()));
        lesson.setThumbnailSmallPath(trimOrNull(req.thumbnailSmallPath()));
        lesson.setIsPremium(Boolean.TRUE.equals(req.isPremium()));
        lesson.setStatus(status);
        lesson.setPosition(req.position() != null ? req.position() : 0);
        lesson.setCreatedBy(req.createdBy());
        if ("publiee".equals(status)) {
            lesson.setPublishedAt(OffsetDateTime.now());
        }

        Lesson saved = lessonRepository.save(lesson);
        announceIfNewlyPublished(saved, null);
        return toResponse(saved);
    }

    public LessonResponse updateLesson(Integer id, LessonRequest req) {
        Lesson lesson = findLesson(id);
        Chapter chapter = taxonomyService.findChapter(req.chapterId());
        String status = req.status() != null ? req.status() : lesson.getStatus();
        String videoPath = req.videoPath() != null ? trimOrNull(req.videoPath()) : lesson.getVideoPath();

        validatePublishRequirements(status, videoPath);

        lesson.setChapter(chapter);
        lesson.setTitle(req.title().trim());
        lesson.setDescription(trimOrNull(req.description()));
        if (req.durationSeconds() != null) lesson.setDurationSeconds(req.durationSeconds());
        lesson.setVideoPath(videoPath);
        lesson.setThumbnailPath(trimOrNull(req.thumbnailPath()));
        lesson.setThumbnailSmallPath(trimOrNull(req.thumbnailSmallPath()));
        if (req.isPremium() != null) lesson.setIsPremium(req.isPremium());
        if (req.position() != null) lesson.setPosition(req.position());

        String previousStatus = lesson.getStatus();
        applyStatus(lesson, status);
        Lesson saved = lessonRepository.save(lesson);
        announceIfNewlyPublished(saved, previousStatus);
        return toResponse(saved);
    }

    public LessonResponse updateLessonStatus(Integer id, String status) {
        Lesson lesson = findLesson(id);
        validatePublishRequirements(status, lesson.getVideoPath());
        String previousStatus = lesson.getStatus();
        applyStatus(lesson, status);
        Lesson saved = lessonRepository.save(lesson);
        announceIfNewlyPublished(saved, previousStatus);
        return toResponse(saved);
    }

    public void deleteLesson(Integer id) {
        Lesson lesson = findLesson(id);
        lessonRepository.delete(lesson);
    }

    public ViewCountResponse incrementViews(Integer id) {
        int updated = lessonRepository.incrementViewCount(id);
        if (updated == 0) {
            throw new ResourceNotFoundException("Leçon introuvable : " + id);
        }
        Lesson lesson = findLesson(id);
        return new ViewCountResponse(lesson.getId(), lesson.getViewCount());
    }

    /** Annonce la leçon seulement quand elle PASSE à « publiee ». */
    private void announceIfNewlyPublished(Lesson lesson, String previousStatus) {
        if ("publiee".equals(lesson.getStatus()) && !"publiee".equals(previousStatus)) {
            events.publishEvent(new LessonPublished(lesson.getId(), lesson.getChapter().getClassId()));
        }
    }

    private void validatePublishRequirements(String status, String videoPath) {
        if ("publiee".equals(status) && (videoPath == null || videoPath.isBlank())) {
            throw new BadRequestException("Une leçon publiée doit contenir une vidéo.");
        }
    }

    private void applyStatus(Lesson lesson, String status) {
        lesson.setStatus(status);
        if ("publiee".equals(status) && lesson.getPublishedAt() == null) {
            lesson.setPublishedAt(OffsetDateTime.now());
        } else if ("brouillon".equals(status)) {
            lesson.setPublishedAt(null);
        }
    }

    private Lesson findLesson(Integer id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leçon introuvable : " + id));
    }

    private LessonResponse toResponse(Lesson l) {
        Chapter ch = l.getChapter();
        SchoolClass sc = classRepository.findById(ch.getClassId()).orElse(null);
        Subject sub = subjectRepository.findById(ch.getSubjectId()).orElse(null);
        return new LessonResponse(
                l.getId(),
                ch.getId(),
                ch.getTitle(),
                ch.getClassId(),
                sc != null ? sc.getName() : "",
                ch.getSubjectId(),
                sub != null ? sub.getName() : "",
                sub != null ? sub.getColorHex() : "#2A5CAA",
                l.getTitle(),
                l.getDescription(),
                l.getDurationSeconds(),
                l.getVideoPath(),
                l.getThumbnailPath(),
                l.getThumbnailSmallPath(),
                l.getIsPremium(),
                l.getStatus(),
                l.getPosition(),
                l.getViewCount(),
                l.getCreatedAt(),
                l.getUpdatedAt(),
                l.getPublishedAt()
        );
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}


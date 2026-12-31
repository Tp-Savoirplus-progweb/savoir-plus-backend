package cm.savoirplus.catalog.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cm.savoirplus.catalog.dto.LessonDtos.LessonRequest;
import cm.savoirplus.catalog.entity.Chapter;
import cm.savoirplus.catalog.entity.Lesson;
import cm.savoirplus.catalog.notification.LessonPublished;
import cm.savoirplus.catalog.repository.LessonRepository;
import cm.savoirplus.catalog.repository.SchoolClassRepository;
import cm.savoirplus.catalog.repository.SubjectRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

/** Quand l'événement « leçon publiée » est-il émis ? */
@ExtendWith(MockitoExtension.class)
class LessonPublicationTest {

    @Mock private LessonRepository lessonRepository;
    @Mock private TaxonomyService taxonomyService;
    @Mock private SchoolClassRepository classRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private ApplicationEventPublisher events;

    @InjectMocks
    private LessonService lessonService;

    private Chapter chapter() {
        Chapter chapter = new Chapter();
        chapter.setId(1);
        chapter.setClassId(2);
        chapter.setSubjectId(1);
        return chapter;
    }

    /** Une leçon déjà en base, avec le statut voulu. */
    private void existingLesson(String status) {
        Lesson lesson = new Lesson();
        lesson.setId(7);
        lesson.setChapter(chapter());
        lesson.setStatus(status);
        lesson.setVideoPath("videos/a.mp4");
        when(lessonRepository.findById(7)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(any())).thenReturn(lesson);
    }

    private LessonRequest request(String status) {
        return new LessonRequest(1, "Pythagore", null, 300, "videos/a.mp4", null, null, false, status, 1, 1);
    }

    private void create(String status) {
        when(taxonomyService.findChapter(1)).thenReturn(chapter());
        when(lessonRepository.save(any())).thenAnswer(call -> {
            Lesson lesson = call.getArgument(0);
            lesson.setId(7); // la base donne le numéro
            return lesson;
        });
        lessonService.createLesson(request(status));
    }

    @Test
    void announcedWhenCreatedPublished() {
        create("publiee");
        verify(events).publishEvent(new LessonPublished(7, 2));
    }

    @Test
    void notAnnouncedForNewDraft() {
        create("brouillon");
        verifyNoInteractions(events);
    }

    @Test
    void announcedWhenUpdatedToPublished() {
        existingLesson("brouillon");
        when(taxonomyService.findChapter(1)).thenReturn(chapter());

        lessonService.updateLesson(7, request("publiee"));

        verify(events).publishEvent(new LessonPublished(7, 2));
    }

    @Test
    void announcedWhenStatusChangesToPublished() {
        existingLesson("brouillon");
        lessonService.updateLessonStatus(7, "publiee");
        verify(events).publishEvent(new LessonPublished(7, 2));
    }

    @Test
    void notAnnouncedWhenAlreadyPublished() {
        existingLesson("publiee");
        when(taxonomyService.findChapter(1)).thenReturn(chapter());

        lessonService.updateLesson(7, request("publiee"));
        lessonService.updateLesson(7, request(null)); // statut non envoyé : inchangé
        lessonService.updateLessonStatus(7, "publiee");

        verifyNoInteractions(events);
    }

    @Test
    void notAnnouncedWhenBackToDraft() {
        existingLesson("publiee");
        lessonService.updateLessonStatus(7, "brouillon");
        verifyNoInteractions(events);
    }
}

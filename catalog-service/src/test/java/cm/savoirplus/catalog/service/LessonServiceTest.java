package cm.savoirplus.catalog.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cm.savoirplus.catalog.dto.LessonDtos.*;
import cm.savoirplus.catalog.entity.Chapter;
import cm.savoirplus.catalog.entity.Lesson;
import cm.savoirplus.catalog.exception.BadRequestException;
import cm.savoirplus.catalog.exception.ResourceNotFoundException;
import cm.savoirplus.catalog.repository.LessonRepository;
import cm.savoirplus.catalog.repository.SchoolClassRepository;
import cm.savoirplus.catalog.repository.SubjectRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock private LessonRepository lessonRepository;
    @Mock private TaxonomyService taxonomyService;
    @Mock private SchoolClassRepository classRepository;
    @Mock private SubjectRepository subjectRepository;

    @InjectMocks
    private LessonService lessonService;

    @Test
    void createLesson_publishedWithoutVideoThrowsBadRequest() {
        Chapter ch = new Chapter();
        ch.setId(1);
        when(taxonomyService.findChapter(1)).thenReturn(ch);

        LessonRequest req = new LessonRequest(
                1, "Pythagore", "Desc", 300, null, null, null, false, "publiee", 1, 1);

        assertThrows(BadRequestException.class, () -> lessonService.createLesson(req));
    }

    @Test
    void getLesson_draftHiddenForNonAdmin() {
        Chapter ch = new Chapter();
        ch.setId(1);
        ch.setClassId(2);
        ch.setSubjectId(1);
        Lesson draft = new Lesson();
        draft.setId(11);
        draft.setChapter(ch);
        draft.setStatus("brouillon");

        when(lessonRepository.findById(11)).thenReturn(Optional.of(draft));

        assertThrows(ResourceNotFoundException.class, () -> lessonService.getLesson(11, false));
        assertDoesNotThrow(() -> lessonService.getLesson(11, true));
    }

    @Test
    void listLessons_filtersDraftsForNonAdmin() {
        Chapter ch = new Chapter();
        ch.setId(1);
        ch.setClassId(2);
        ch.setSubjectId(1);

        Lesson pub = new Lesson();
        pub.setId(1);
        pub.setChapter(ch);
        pub.setTitle("Publiée");
        pub.setStatus("publiee");

        Lesson draft = new Lesson();
        draft.setId(2);
        draft.setChapter(ch);
        draft.setTitle("Brouillon");
        draft.setStatus("brouillon");

        when(lessonRepository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of(pub, draft));

        List<LessonResponse> studentList = lessonService.listLessons(null, null, null, null, null, null, false);
        assertEquals(1, studentList.size());
        assertEquals("Publiée", studentList.get(0).title());

        List<LessonResponse> adminList = lessonService.listLessons(null, null, null, null, null, null, true);
        assertEquals(2, adminList.size());
    }

    @Test
    void incrementViews_returnsUpdatedCount() {
        Chapter ch = new Chapter();
        ch.setId(1);
        Lesson lesson = new Lesson();
        lesson.setId(1);
        lesson.setChapter(ch);
        lesson.setViewCount(4L);

        when(lessonRepository.incrementViewCount(1)).thenReturn(1);
        when(lessonRepository.findById(1)).thenReturn(Optional.of(lesson));

        ViewCountResponse res = lessonService.incrementViews(1);
        assertEquals(4L, res.viewCount());
    }
}


package cm.savoirplus.learning.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.savoirplus.learning.dto.LikeDtos.LikeResponse;
import cm.savoirplus.learning.entity.LessonLikeId;
import cm.savoirplus.learning.repository.LessonLikeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LessonLikeServiceTest {

    @Mock
    private LessonLikeRepository repository;

    @InjectMocks
    private LessonLikeService service;

    @Test
    void likeInsertsOnceAndReturnsUpdatedCount() {
        when(repository.existsById(new LessonLikeId(10, 5))).thenReturn(true);
        when(repository.countByLessonId(5)).thenReturn(1L);

        LikeResponse response = service.like(10, 5);

        verify(repository).insertIgnore(10, 5);
        assertThat(response.lessonId()).isEqualTo(5);
        assertThat(response.liked()).isTrue();
        assertThat(response.likeCount()).isEqualTo(1L);
    }

    @Test
    void unlikeDeletesAndReturnsUpdatedCount() {
        when(repository.existsById(new LessonLikeId(10, 5))).thenReturn(false);
        when(repository.countByLessonId(5)).thenReturn(0L);

        LikeResponse response = service.unlike(10, 5);

        verify(repository).deleteByUserAndLesson(10, 5);
        assertThat(response.liked()).isFalse();
        assertThat(response.likeCount()).isZero();
    }

    @Test
    void getStatusForAnonymousReturnsCountWithoutLikedFlag() {
        when(repository.countByLessonId(5)).thenReturn(3L);

        LikeResponse response = service.getStatus(null, 5);

        assertThat(response.liked()).isFalse();
        assertThat(response.likeCount()).isEqualTo(3L);
        verify(repository, never()).existsById(any(LessonLikeId.class));
    }
}

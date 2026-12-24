package cm.savoirplus.catalog.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.savoirplus.catalog.search.dto.LessonSearchResultDto;
import cm.savoirplus.catalog.search.dto.SearchResponseDto;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LessonSearchServiceTest {

	private LessonSearchRepository repository;
	private LessonSearchService service;

	@BeforeEach
	void setUp() {
		repository = mock(LessonSearchRepository.class);
		service = new LessonSearchService(repository);
	}

	@Test
	void searchNormalizesQueryAndComputesPagination() {
		LessonSearchResultDto sample = new LessonSearchResultDto(
				1, "Théorème de Pythagore", "Triangle rectangle", 768,
				"images/lesson-01.jpg", "images/lesson-01-small.jpg", false, 3L,
				OffsetDateTime.now(), 1, "Triangles rectangles", 1,
				"Mathématiques", "Mathematics", "#C8B4FC", 2, "4e", 0.5
		);
		when(repository.count("triangle rectangle", 1, null, 2)).thenReturn(15L);
		when(repository.search("triangle rectangle", 1, null, 2, 10, 10)).thenReturn(List.of(sample));

		SearchResponseDto response = service.search("  triangle   rectangle  ", 1, null, 2, 1, 10);

		assertEquals("triangle rectangle", response.query());
		assertEquals(1, response.page());
		assertEquals(10, response.size());
		assertEquals(15L, response.totalElements());
		assertEquals(2, response.totalPages());
		assertEquals(1, response.items().size());
	}

	@Test
	void searchSkipsQueryWhenCountIsZero() {
		when(repository.count("inexistant", null, null, null)).thenReturn(0L);

		SearchResponseDto response = service.search("inexistant", null, null, null, 0, 12);

		assertEquals(0L, response.totalElements());
		assertEquals(0, response.totalPages());
		assertTrue(response.items().isEmpty());
		verify(repository, never()).search("inexistant", null, null, null, 12, 0);
	}

	@Test
	void searchClampsInvalidPageAndOversizedLimit() {
		when(repository.count("", null, null, null)).thenReturn(0L);

		SearchResponseDto response = service.search(null, null, null, null, -3, 500);

		assertEquals(0, response.page());
		assertEquals(50, response.size());
	}
}

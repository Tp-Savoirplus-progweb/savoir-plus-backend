package cm.savoirplus.catalog.search;

import cm.savoirplus.catalog.search.dto.LessonSearchResultDto;
import cm.savoirplus.catalog.search.dto.SearchResponseDto;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service métier de recherche de leçons (normalisation, pagination, filtres).
 */
@Service
public class LessonSearchService {

	private static final int DEFAULT_PAGE_SIZE = 12;
	private static final int MAX_PAGE_SIZE = 50;

	private final LessonSearchRepository repository;

	public LessonSearchService(LessonSearchRepository repository) {
		this.repository = repository;
	}

	public SearchResponseDto search(
			String rawQuery,
			Integer subjectId,
			Integer chapterId,
			Integer classId,
			int page,
			int size
	) {
		String query = rawQuery == null ? "" : rawQuery.trim().replaceAll("\\s+", " ");
		int safePage = Math.max(0, page);
		int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
		int offset = safePage * safeSize;

		long total = repository.count(query, subjectId, chapterId, classId);
		List<LessonSearchResultDto> items = total == 0
				? List.of()
				: repository.search(query, subjectId, chapterId, classId, safeSize, offset);

		int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);

		return new SearchResponseDto(query, items, safePage, safeSize, total, totalPages);
	}
}

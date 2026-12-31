package cm.savoirplus.catalog.search;

import cm.savoirplus.catalog.search.dto.SearchResponseDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST de recherche plein texte dans le catalogue.
 * Exposé via la passerelle sous {@code /api/catalog/lessons/search}
 * et {@code /api/catalog/search} (StripPrefix=1).
 */
@RestController
@RequestMapping("/catalog")
public class LessonSearchController {

	private final LessonSearchService searchService;

	public LessonSearchController(LessonSearchService searchService) {
		this.searchService = searchService;
	}

	@GetMapping({"/lessons/search", "/search"})
	public SearchResponseDto searchLessons(
			@RequestParam(name = "q", required = false) String query,
			@RequestParam(name = "subjectId", required = false) Integer subjectId,
			@RequestParam(name = "chapterId", required = false) Integer chapterId,
			@RequestParam(name = "classId", required = false) Integer classId,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "12") int size
	) {
		return searchService.search(query, subjectId, chapterId, classId, page, size);
	}
}

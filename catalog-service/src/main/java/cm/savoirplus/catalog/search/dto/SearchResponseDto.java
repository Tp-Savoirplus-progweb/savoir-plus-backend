package cm.savoirplus.catalog.search.dto;

import java.util.List;

/**
 * Réponse paginée de l'API de recherche de leçons.
 */
public record SearchResponseDto(
		String query,
		List<LessonSearchResultDto> items,
		int page,
		int size,
		long totalElements,
		int totalPages
) {}

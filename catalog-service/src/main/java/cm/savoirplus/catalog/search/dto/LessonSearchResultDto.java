package cm.savoirplus.catalog.search.dto;

import java.time.OffsetDateTime;

/**
 * Résultat unitaire d'une recherche de leçon dans le catalogue.
 */
public record LessonSearchResultDto(
		Integer id,
		String title,
		String description,
		Integer durationSeconds,
		String thumbnailPath,
		String thumbnailSmallPath,
		Boolean isPremium,
		Long viewCount,
		OffsetDateTime publishedAt,
		Integer chapterId,
		String chapterTitle,
		Integer subjectId,
		String subjectName,
		String subjectNameEn,
		String subjectColorHex,
		Integer classId,
		String className,
		Double rank
) {}

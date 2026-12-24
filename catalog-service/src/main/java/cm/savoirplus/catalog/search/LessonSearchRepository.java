package cm.savoirplus.catalog.search;

import cm.savoirplus.catalog.search.dto.LessonSearchResultDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Recherche plein texte PostgreSQL sur les leçons publiées.
 * Utilise la colonne générée {@code catalogue.lesson.search_vector} (index GIN)
 * avec filtrage optionnel par matière, chapitre et classe.
 */
@Repository
public class LessonSearchRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	public LessonSearchRepository(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<LessonSearchResultDto> search(
			String query,
			Integer subjectId,
			Integer chapterId,
			Integer classId,
			int limit,
			int offset
	) {
		boolean hasQuery = query != null && !query.isBlank();

		StringBuilder sql = new StringBuilder("""
				SELECT
					l.id,
					l.title,
					l.description,
					l.duration_seconds,
					l.thumbnail_path,
					l.thumbnail_small_path,
					l.is_premium,
					l.view_count,
					l.published_at,
					c.id AS chapter_id,
					c.title AS chapter_title,
					s.id AS subject_id,
					s.name AS subject_name,
					s.name_en AS subject_name_en,
					s.color_hex AS subject_color_hex,
					cl.id AS class_id,
					cl.name AS class_name,
				""");

		if (hasQuery) {
			sql.append(" ts_rank_cd(l.search_vector, websearch_to_tsquery('french', :query)) AS rank ");
		} else {
			sql.append(" 0.0::double precision AS rank ");
		}

		sql.append("""
				FROM catalogue.lesson l
				JOIN catalogue.chapter c ON c.id = l.chapter_id
				JOIN catalogue.subject s ON s.id = c.subject_id
				JOIN catalogue.class cl ON cl.id = c.class_id
				WHERE l.status = 'publiee'
				""");

		MapSqlParameterSource params = new MapSqlParameterSource();
		appendFilters(sql, params, query, hasQuery, subjectId, chapterId, classId);

		if (hasQuery) {
			sql.append(" ORDER BY rank DESC, l.published_at DESC NULLS LAST, l.id DESC ");
		} else {
			sql.append(" ORDER BY l.published_at DESC NULLS LAST, l.id DESC ");
		}

		sql.append(" LIMIT :limit OFFSET :offset ");
		params.addValue("limit", limit);
		params.addValue("offset", offset);

		return jdbcTemplate.query(sql.toString(), params, this::mapRow);
	}

	public long count(String query, Integer subjectId, Integer chapterId, Integer classId) {
		boolean hasQuery = query != null && !query.isBlank();

		StringBuilder sql = new StringBuilder("""
				SELECT COUNT(*)
				FROM catalogue.lesson l
				JOIN catalogue.chapter c ON c.id = l.chapter_id
				WHERE l.status = 'publiee'
				""");

		MapSqlParameterSource params = new MapSqlParameterSource();
		appendFilters(sql, params, query, hasQuery, subjectId, chapterId, classId);

		Long total = jdbcTemplate.queryForObject(sql.toString(), params, Long.class);
		return total == null ? 0L : total;
	}

	private void appendFilters(
			StringBuilder sql,
			MapSqlParameterSource params,
			String query,
			boolean hasQuery,
			Integer subjectId,
			Integer chapterId,
			Integer classId
	) {
		if (hasQuery) {
			sql.append("""
					 AND (
						l.search_vector @@ websearch_to_tsquery('french', :query)
						OR l.title ILIKE :likeQuery
					 )
					""");
			params.addValue("query", query);
			params.addValue("likeQuery", "%" + query + "%");
		}
		if (subjectId != null) {
			sql.append(" AND c.subject_id = :subjectId ");
			params.addValue("subjectId", subjectId);
		}
		if (chapterId != null) {
			sql.append(" AND l.chapter_id = :chapterId ");
			params.addValue("chapterId", chapterId);
		}
		if (classId != null) {
			sql.append(" AND c.class_id = :classId ");
			params.addValue("classId", classId);
		}
	}

	private LessonSearchResultDto mapRow(ResultSet rs, int rowNum) throws SQLException {
		return new LessonSearchResultDto(
				rs.getInt("id"),
				rs.getString("title"),
				rs.getString("description"),
				rs.getInt("duration_seconds"),
				rs.getString("thumbnail_path"),
				rs.getString("thumbnail_small_path"),
				rs.getBoolean("is_premium"),
				rs.getLong("view_count"),
				rs.getObject("published_at", OffsetDateTime.class),
				rs.getInt("chapter_id"),
				rs.getString("chapter_title"),
				rs.getInt("subject_id"),
				rs.getString("subject_name"),
				rs.getString("subject_name_en"),
				rs.getString("subject_color_hex"),
				rs.getInt("class_id"),
				rs.getString("class_name"),
				rs.getDouble("rank")
		);
	}
}

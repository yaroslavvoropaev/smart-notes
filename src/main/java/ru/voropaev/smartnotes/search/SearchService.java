package ru.voropaev.smartnotes.search;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import ru.voropaev.smartnotes.search.dto.SearchResult;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private static final String SEARCH_SQL = """
            SELECT d.id            AS document_id,
                   d.original_filename,
                   d.collection_id,
                   c.page_number,
                   ts_headline('russian', c.content, q,
                               'StartSel=<mark>, StopSel=</mark>, MaxWords=35, MinWords=15') AS snippet,
                   ts_rank(c.search_vector, q) AS rank
            FROM document_chunk c
                     JOIN document d ON d.id = c.document_id,
                 websearch_to_tsquery('russian', :query) q
            WHERE c.search_vector @@ q
              AND (CAST(:collectionId AS BIGINT) IS NULL OR d.collection_id = :collectionId)
            ORDER BY rank DESC
            LIMIT 20
            """;

    private final JdbcClient jdbcClient;

    public List<SearchResult> search(String query, Long collectionId) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return jdbcClient.sql(SEARCH_SQL)
                .param("query", query)
                .param("collectionId", collectionId)
                .query(SearchResult.class)
                .list();
    }
}
package ru.voropaev.smartnotes.search;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.voropaev.smartnotes.search.dto.SearchResult;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    List<SearchResult> search(@RequestParam String q,
                              @RequestParam(required = false) Long collectionId) {
        return searchService.search(q, collectionId);
    }
}
package ru.voropaev.smartnotes.search.dto;

public record SearchResult(
        Long documentId,
        String originalFilename,
        Long collectionId,
        Integer pageNumber,
        String snippet,
        double rank
) {
}
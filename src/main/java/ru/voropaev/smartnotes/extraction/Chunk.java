package ru.voropaev.smartnotes.extraction;

public record Chunk(
        int index,
        Integer pageNumber,
        String content
) {
}
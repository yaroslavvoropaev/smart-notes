package ru.voropaev.smartnotes.extraction;

import ru.voropaev.smartnotes.extraction.extractor.ExtractedPart;

import java.util.ArrayList;
import java.util.List;

public final class TextChunker {

    private static final int MAX_CHUNK_LENGTH = 2000;

    private TextChunker() {
    }

    public static List<Chunk> chunk(List<ExtractedPart> parts) {
        List<Chunk> chunks = new ArrayList<>();
        for (ExtractedPart part : parts) {
            String text = normalize(part.text());
            int start = 0;
            while (start < text.length()) {
                int end = Math.min(start + MAX_CHUNK_LENGTH, text.length());
                if (end < text.length()) {
                    int space = text.lastIndexOf(' ', end);
                    if (space > start) {
                        end = space;
                    }
                }
                String content = text.substring(start, end).strip();
                if (!content.isEmpty()) {
                    chunks.add(new Chunk(chunks.size(), part.pageNumber(), content));
                }
                start = end;
            }
        }
        return chunks;
    }

    private static String normalize(String text) {
        return text.replace("\u0000", "")
                .replaceAll("\\s+", " ")
                .strip();
    }
}
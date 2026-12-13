package ru.voropaev.smartnotes.extraction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ru.voropaev.smartnotes.document.Document;
import ru.voropaev.smartnotes.document.DocumentRepository;
import ru.voropaev.smartnotes.document.chunk.DocumentChunk;
import ru.voropaev.smartnotes.document.chunk.DocumentChunkRepository;
import ru.voropaev.smartnotes.document.storage.FileStorage;
import ru.voropaev.smartnotes.extraction.exception.ExtractionException;
import ru.voropaev.smartnotes.extraction.extractor.ExtractedPart;
import ru.voropaev.smartnotes.extraction.extractor.TextExtractor;

import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExtractionService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final FileStorage storage;
    private final List<TextExtractor> extractors;

    @Async
    public void process(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            return;
        }

        document.markProcessing();
        documentRepository.save(document);

        try {
            TextExtractor extractor = extractors.stream()
                    .filter(e -> e.supports(document.getFileType()))
                    .findFirst()
                    .orElseThrow(() -> new ExtractionException("No extractor for " + document.getFileType()));

            List<ExtractedPart> parts;
            try (InputStream in = storage.open(document.getStorageKey())) {
                parts = extractor.extract(in);
            }

            List<Chunk> chunks = TextChunker.chunk(parts);
            if (chunks.isEmpty()) {
                throw new ExtractionException("Document contains no text");
            }

            chunkRepository.saveAll(chunks.stream()
                    .map(c -> new DocumentChunk(document, c.index(), c.pageNumber(), c.content()))
                    .toList());

            document.markReady();
            documentRepository.save(document);
            log.info("Document {} processed: {} chunks", documentId, chunks.size());
        } catch (Exception e) {
            log.warn("Document {} processing failed", documentId, e);
            String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            document.markFailed(message);
            documentRepository.save(document);
        }
    }
}
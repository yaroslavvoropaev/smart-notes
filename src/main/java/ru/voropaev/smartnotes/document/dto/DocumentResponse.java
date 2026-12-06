package ru.voropaev.smartnotes.document.dto;

import ru.voropaev.smartnotes.document.Document;
import ru.voropaev.smartnotes.document.DocumentStatus;
import ru.voropaev.smartnotes.document.FileType;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        Long collectionId,
        String originalFilename,
        FileType fileType,
        Long sizeBytes,
        DocumentStatus status,
        String errorMessage,
        Instant uploadedAt
) {
    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getCollection() == null ? null : document.getCollection().getId(),
                document.getOriginalFilename(),
                document.getFileType(),
                document.getSizeBytes(),
                document.getStatus(),
                document.getErrorMessage(),
                document.getUploadedAt()
        );
    }
}

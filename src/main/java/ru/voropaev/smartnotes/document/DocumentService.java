package ru.voropaev.smartnotes.document;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.voropaev.smartnotes.collection.CollectionService;
import ru.voropaev.smartnotes.collection.NoteCollection;
import ru.voropaev.smartnotes.document.dto.DocumentContent;
import ru.voropaev.smartnotes.document.dto.DocumentResponse;
import ru.voropaev.smartnotes.document.exception.DocumentNotFoundException;
import ru.voropaev.smartnotes.document.exception.DuplicateDocumentException;
import ru.voropaev.smartnotes.document.exception.IncorrectFileException;
import ru.voropaev.smartnotes.document.storage.FileStorage;
import ru.voropaev.smartnotes.document.storage.StoredFile;
import ru.voropaev.smartnotes.document.storage.exception.StorageException;
import ru.voropaev.smartnotes.extraction.ExtractionService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final String COLLECTION_SHA256_UNIQUE = "uk_document_collection_sha256";

    private final CollectionService collectionService;
    private final FileStorage storage;
    private final DocumentRepository documentRepository;
    private final ExtractionService extractionService;

    public DocumentResponse upload(MultipartFile file, Long collectionId) {
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null) {
            throw new IncorrectFileException("File is empty");
        }

        if (file.getOriginalFilename().length() > 255) {
            throw new IncorrectFileException("Length of name is more 255 characters");
        }
        String filename = file.getOriginalFilename();
        FileType fileType = FileType.fromFilename(filename)
                .orElseThrow(() -> new IncorrectFileException(
                        "Unsupported file type: '" + filename + "'"));
        NoteCollection collection = collectionId == null ? null : collectionService.findOrThrow(collectionId);

        StoredFile stored;
        try (InputStream in = file.getInputStream()) {
            stored = storage.store(in);
        } catch (IOException e) {
            throw new StorageException("Failed to read uploaded file", e);
        }

        Document saved;
        try {
            Document document = Document.builder()
                    .collection(collection)
                    .originalFilename(filename)
                    .fileType(fileType)
                    .sizeBytes(stored.sizeBytes())
                    .sha256(stored.sha256())
                    .storageKey(stored.storageKey())
                    .build();
            saved = documentRepository.saveAndFlush(document);
        } catch (RuntimeException exception) {
            deleteFileQuietly(stored.storageKey());
            if (exception instanceof DataIntegrityViolationException violationException && isDuplicate(violationException)) {
                throw new DuplicateDocumentException(filename);
            }
            throw exception;
        }

        extractionService.process(saved.getId());
        return DocumentResponse.from(saved);
    }

    public void delete(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));


        documentRepository.delete(document);
        deleteFileQuietly(document.getStorageKey());

    }


    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocuments(Long collectionId) {
        if (collectionId == null) {
            return documentRepository.findAll(Sort.by("uploadedAt").descending()).stream()
                    .map(DocumentResponse::from)
                    .toList();
        }

        return documentRepository.findByCollectionIdOrderByUploadedAtDesc(collectionId).stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException(id));
        return DocumentResponse.from(document);
    }

    public DocumentContent openContent(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException(id));
        InputStream stream = storage.open(document.getStorageKey());
        return new DocumentContent(
                document.getOriginalFilename(),
                document.getFileType(),
                document.getSizeBytes(),
                stream
        );
    }

    private static boolean isDuplicate(DataIntegrityViolationException exception) {
        return exception.getCause() instanceof ConstraintViolationException cve
                && COLLECTION_SHA256_UNIQUE.equals(cve.getConstraintName());
    }

    private void deleteFileQuietly(String storageKey) {
        try {
            storage.delete(storageKey);
        } catch (RuntimeException e) {
            log.warn("Failed to delete orphan file {}", storageKey, e);
        }
    }
}

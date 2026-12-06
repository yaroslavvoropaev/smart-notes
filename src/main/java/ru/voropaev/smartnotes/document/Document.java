package ru.voropaev.smartnotes.document;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.voropaev.smartnotes.collection.NoteCollection;

import java.time.Instant;

@Entity
@Table(name = "document")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id")
    private NoteCollection collection;

    @Column(nullable = false)
    private String originalFilename;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private FileType fileType;

    @Column(nullable = false)
    private Long sizeBytes;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 64)
    private String sha256;

    @Column(nullable = false, length = 64)
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private DocumentStatus status;

    @Column(nullable = false, updatable = false)
    private Instant uploadedAt;

    private String errorMessage;

    @Builder
    public Document(NoteCollection collection, String originalFilename, FileType fileType,
                    long sizeBytes, String sha256, String storageKey) {
        this.collection = collection;
        this.originalFilename = originalFilename;
        this.fileType = fileType;
        this.sizeBytes = sizeBytes;
        this.sha256 = sha256;
        this.storageKey = storageKey;
        this.status = DocumentStatus.PENDING;
        this.uploadedAt = Instant.now();
    }

    public void markProcessing() {
        this.status = DocumentStatus.PROCESSING;
        this.errorMessage = null;
    }

    public void markReady() {
        if (status != DocumentStatus.PROCESSING) {
            throw new IllegalStateException("Document " + id + " can't become READY from " + status);
        }
        this.status = DocumentStatus.READY;
    }

    public void markFailed(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Failure message is required");
        }
        this.status = DocumentStatus.FAILED;
        this.errorMessage = message;
    }
}

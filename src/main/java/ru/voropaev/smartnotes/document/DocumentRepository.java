package ru.voropaev.smartnotes.document;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByCollectionId(Long collectionId);

    List<Document> findByCollectionIdOrderByUploadedAtDesc(Long collectionId);
}

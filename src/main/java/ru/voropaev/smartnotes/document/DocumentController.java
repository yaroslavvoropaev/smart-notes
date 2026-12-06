package ru.voropaev.smartnotes.document;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.voropaev.smartnotes.document.dto.DocumentResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import ru.voropaev.smartnotes.document.dto.DocumentContent;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    ResponseEntity<DocumentResponse> createDocument(@RequestParam("file") MultipartFile file,
                                                    @RequestParam(required = false) Long collectionId) {
        DocumentResponse response = documentService.upload(file, collectionId);
        URI location = URI.create("/api/documents/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    ResponseEntity<List<DocumentResponse>> getDocuments(@RequestParam(required = false) Long collectionId) {
        return ResponseEntity.ok(documentService.getDocuments(collectionId));
    }

    @GetMapping("/{id}")
    ResponseEntity<DocumentResponse> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocument(id));
    }


    @GetMapping("/{id}/content")
    ResponseEntity<Resource> getContent(@PathVariable Long id) {
        DocumentContent content = documentService.openContent(id);
        FileType type = content.fileType();

        ContentDisposition disposition = (type.isInline()
                ? ContentDisposition.inline()
                : ContentDisposition.attachment())
                .filename(content.filename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(type.getMediaType())
                .contentLength(content.sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(new InputStreamResource(content.stream()));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

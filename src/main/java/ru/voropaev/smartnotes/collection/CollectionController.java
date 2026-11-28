package ru.voropaev.smartnotes.collection;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.voropaev.smartnotes.collection.dto.CollectionResponse;
import ru.voropaev.smartnotes.collection.dto.CreateCollectionRequest;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @PostMapping
    ResponseEntity<CollectionResponse> createCollection(@RequestBody @Valid CreateCollectionRequest request) {
        CollectionResponse response = collectionService.create(request);
        URI location = URI.create("/api/collections/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    ResponseEntity<List<CollectionResponse>> getCollections() {
        return ResponseEntity.ok(collectionService.getCollections());
    }

    @GetMapping("/{id}")
    ResponseEntity<CollectionResponse> getCollection(@PathVariable Long id) {
        return ResponseEntity.ok(collectionService.getCollection(id));
    }

    @PutMapping("/{id}")
    ResponseEntity<CollectionResponse> updateCollection(@PathVariable Long id,
                                                        @RequestBody @Valid CreateCollectionRequest request) {
        return ResponseEntity.ok(collectionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCollection(@PathVariable Long id) {
        collectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

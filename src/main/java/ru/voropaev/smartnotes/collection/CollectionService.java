package ru.voropaev.smartnotes.collection;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.voropaev.smartnotes.collection.dto.CollectionResponse;
import ru.voropaev.smartnotes.collection.dto.CreateCollectionRequest;
import ru.voropaev.smartnotes.collection.exception.CollectionNotFoundException;
import ru.voropaev.smartnotes.collection.exception.DuplicateCollectionNameException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionService {

    private static final String NAME_UNIQUE_CONSTRAINT = "collection_name_key";

    private final NoteCollectionRepository noteCollectionRepository;

    @Transactional
    public CollectionResponse create(CreateCollectionRequest request) {
        if (noteCollectionRepository.existsByName(request.name())) {
            throw new DuplicateCollectionNameException(request.name());
        }
        NoteCollection collection = new NoteCollection(request.name(), request.description());
        try {
            noteCollectionRepository.saveAndFlush(collection);
        } catch (DataIntegrityViolationException exception) {
            throw translate(exception, request.name());
        }
        return CollectionResponse.from(collection);
    }

    @Transactional(readOnly = true)
    public List<CollectionResponse> getCollections() {
        return noteCollectionRepository.findAll(Sort.by("name")).stream()
                .map(CollectionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CollectionResponse getCollection(Long id) {
        return CollectionResponse.from(findOrThrow(id));
    }

    @Transactional
    public CollectionResponse update(Long id, CreateCollectionRequest request) {
        NoteCollection collection = findOrThrow(id);
        if (noteCollectionRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new DuplicateCollectionNameException(request.name());
        }
        collection.update(request.name(), request.description());
        try {
            noteCollectionRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw translate(exception, request.name());
        }
        return CollectionResponse.from(collection);
    }

    @Transactional
    public void delete(Long id) {
        noteCollectionRepository.delete(findOrThrow(id));
    }



    public NoteCollection findOrThrow(Long id) {
        return noteCollectionRepository.findById(id)
                .orElseThrow(() -> new CollectionNotFoundException(id));
    }

    private static RuntimeException translate(DataIntegrityViolationException exception, String name) {
        if (exception.getCause() instanceof ConstraintViolationException cve
                && NAME_UNIQUE_CONSTRAINT.equals(cve.getConstraintName())) {
            return new DuplicateCollectionNameException(name);
        }
        return exception;
    }
}

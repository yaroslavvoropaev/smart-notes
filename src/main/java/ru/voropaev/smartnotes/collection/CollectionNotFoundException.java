package ru.voropaev.smartnotes.collection;

public class CollectionNotFoundException extends RuntimeException {
    public CollectionNotFoundException(Long id) {
        super("Collection " + id + " not found");
    }
}

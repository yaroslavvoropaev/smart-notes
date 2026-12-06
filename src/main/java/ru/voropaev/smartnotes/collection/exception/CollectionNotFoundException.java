package ru.voropaev.smartnotes.collection.exception;

public class CollectionNotFoundException extends RuntimeException {
    public CollectionNotFoundException(Long id) {
        super("Collection " + id + " not found");
    }
}

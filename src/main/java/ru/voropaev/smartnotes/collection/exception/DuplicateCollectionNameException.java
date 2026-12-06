package ru.voropaev.smartnotes.collection.exception;

public class DuplicateCollectionNameException extends RuntimeException {
    public DuplicateCollectionNameException(String name) {
        super("Collection with name '" + name + "' already exists");
    }
}

package ru.voropaev.smartnotes.collection;

public class DuplicateCollectionNameException extends RuntimeException {
    public DuplicateCollectionNameException(String name) {
        super("Collection with name '" + name + "' already exists");
    }
}

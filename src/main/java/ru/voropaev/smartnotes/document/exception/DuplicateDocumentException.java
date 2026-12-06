package ru.voropaev.smartnotes.document.exception;

public class DuplicateDocumentException extends RuntimeException {
    public DuplicateDocumentException(String filename) {
        super("File '" + filename + "' is already in this collection");
    }
}

package ru.voropaev.smartnotes.document.storage;

public record StoredFile(String storageKey, long sizeBytes, String sha256) {

}

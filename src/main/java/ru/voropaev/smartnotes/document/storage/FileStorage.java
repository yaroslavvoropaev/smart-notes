package ru.voropaev.smartnotes.document.storage;

import java.io.InputStream;


public interface FileStorage {
    StoredFile store(InputStream content);

    InputStream open(String storageKey);

    void delete(String storageKey);
}

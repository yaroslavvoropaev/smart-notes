package ru.voropaev.smartnotes.document.dto;

import ru.voropaev.smartnotes.document.FileType;

import java.io.InputStream;


public record DocumentContent(
        String filename,
        FileType fileType,
        long sizeBytes,
        InputStream stream
) {
}

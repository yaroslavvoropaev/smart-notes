package ru.voropaev.smartnotes.document;

import lombok.Getter;

import java.util.Locale;
import java.util.Optional;

@Getter
public enum FileType {
    PDF("pdf"),
    DOCX("docx"),
    TXT("txt"),
    MD("md");

    private final String extension;

    FileType(String extension) {
        this.extension = extension;
    }

    public static Optional<FileType> fromFilename(String filename) {
        if (filename == null) {
            return Optional.empty();
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == filename.length() - 1) {
            return Optional.empty();
        }
        String extension = filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        for (FileType type : values()) {
            if (type.extension.equals(extension)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}

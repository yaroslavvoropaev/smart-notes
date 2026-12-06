package ru.voropaev.smartnotes.document;

import lombok.Getter;
import org.springframework.http.MediaType;

import java.util.Locale;
import java.util.Optional;

@Getter
public enum FileType {
    PDF("pdf", MediaType.APPLICATION_PDF, true),
    DOCX("docx", MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"), false),
    TXT("txt", MediaType.parseMediaType("text/plain;charset=UTF-8"), true),
    MD("md", MediaType.parseMediaType("text/markdown;charset=UTF-8"), false);

    private final String extension;
    private final MediaType mediaType;
    private final boolean inline;

    FileType(String extension, MediaType mediaType, boolean inline) {
        this.extension = extension;
        this.mediaType = mediaType;
        this.inline = inline;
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

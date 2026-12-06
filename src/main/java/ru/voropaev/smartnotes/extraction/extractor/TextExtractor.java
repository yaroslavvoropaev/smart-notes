package ru.voropaev.smartnotes.extraction.extractor;

import ru.voropaev.smartnotes.document.FileType;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface TextExtractor {
    boolean supports(FileType type);

    List<ExtractedPart> extract(InputStream in) throws IOException;
}

package ru.voropaev.smartnotes.extraction.extractor;

import org.springframework.stereotype.Component;
import ru.voropaev.smartnotes.document.FileType;
import ru.voropaev.smartnotes.extraction.TextDecoder;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class TxtExtractor implements TextExtractor {

    @Override
    public boolean supports(FileType type) {
        return type == FileType.TXT || type == FileType.MD;
    }

    @Override
    public List<ExtractedPart> extract(InputStream in) throws IOException {
        String text = TextDecoder.decode(in.readAllBytes());
        return List.of(new ExtractedPart(null, text));
    }
}
package ru.voropaev.smartnotes.extraction.extractor;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import ru.voropaev.smartnotes.document.FileType;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class DocxExtractor implements TextExtractor {

    @Override
    public boolean supports(FileType type) {
        return type == FileType.DOCX;
    }

    @Override
    public List<ExtractedPart> extract(InputStream in) throws IOException {
        try (XWPFWordExtractor extractor = new XWPFWordExtractor(new XWPFDocument(in))) {
            return List.of(new ExtractedPart(null, extractor.getText()));
        }
    }
}
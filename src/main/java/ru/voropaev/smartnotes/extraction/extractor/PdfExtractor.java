package ru.voropaev.smartnotes.extraction.extractor;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import ru.voropaev.smartnotes.document.FileType;
import ru.voropaev.smartnotes.extraction.exception.ExtractionException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfExtractor implements TextExtractor {

    @Override
    public boolean supports(FileType type) {
        return type == FileType.PDF;
    }

    @Override
    public List<ExtractedPart> extract(InputStream in) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(in.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            List<ExtractedPart> parts = new ArrayList<>();

            for (int page = 1; page <= pdf.getNumberOfPages(); page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String text = stripper.getText(pdf);
                if (!text.isBlank()) {
                    parts.add(new ExtractedPart(page, text));
                }
            }

            if (parts.isEmpty()) {
                throw new ExtractionException("PDF has no text layer (may be scanned document)");
            }
            return parts;
        }
    }
}
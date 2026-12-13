package org.dpp.backend.aisuggestions;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.dpp.backend.exceptions.InvalidPdfException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class PdfTextService {

    private final int maxTextLength;

    public PdfTextService(@Value("${app.ai.max-text-length}") int maxTextLength) {
        this.maxTextLength = maxTextLength;
    }

    public String extractText(byte[] bytes) {
        String text;
        try (PDDocument document = Loader.loadPDF(bytes)) {
            text = new PDFTextStripper().getText(document);
            if (text.isBlank()) {
                throw new InvalidPdfException();
            }

        } catch (IOException e) {
            throw new InvalidPdfException();
        }
        return text.substring(0, Math.min(text.length(), maxTextLength));
    }
}

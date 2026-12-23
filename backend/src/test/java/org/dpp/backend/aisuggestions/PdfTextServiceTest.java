package org.dpp.backend.aisuggestions;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.dpp.backend.exceptions.InvalidPdfException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PdfTextServiceTest {

    private final PdfTextService pdfTextService = new PdfTextService(20000);

    @Test
    void extractText_returnsText_whenPdfHasText() throws IOException {
        byte[] pdf = pdfWithText("Zellchemie: Lithium-Eisenphosphat");

        String text = pdfTextService.extractText(pdf);

        assertThat(text).contains("Zellchemie: Lithium-Eisenphosphat");
    }

    @Test
    void extractText_throws_whenFileIsNoPdf() {
        byte[] noPdf = "kein pdf".getBytes();

        assertThatThrownBy(() -> pdfTextService.extractText(noPdf))
                .isInstanceOf(InvalidPdfException.class);
    }

    @Test
    void extractText_throws_whenPdfHasNoText() throws IOException {
        byte[] emptyPdf = pdfWithText(null);

        assertThatThrownBy(() -> pdfTextService.extractText(emptyPdf))
                .isInstanceOf(InvalidPdfException.class);
    }

    @Test
    void extractText_cutsText_whenLongerThanMaxLength() throws IOException {
        PdfTextService shortLimitService = new PdfTextService(10);
        byte[] pdf = pdfWithText("Zellchemie: Lithium-Eisenphosphat");

        String text = shortLimitService.extractText(pdf);

        assertThat(text).hasSize(10).isEqualTo("Zellchemie");
    }

    // Erzeugt ein PDF mit einer Seite; text = null ergibt eine leere Seite ohne Text
    private byte[] pdfWithText(String text) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            if (text != null) {
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    content.beginText();
                    content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                    content.newLineAtOffset(50, 700);
                    content.showText(text);
                    content.endText();
                }
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }
}

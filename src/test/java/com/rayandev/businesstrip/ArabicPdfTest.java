package com.rayandev.businesstrip;

import org.junit.jupiter.api.Test;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;

import java.io.FileOutputStream;

public class ArabicPdfTest {


    @Test
    void generateArabicPdf() throws Exception {
        ClassPathResource resource =
                new ClassPathResource("fonts/Amiri-Regular.ttf");

        byte[] fontBytes = resource.getContentAsByteArray();

        BaseFont baseFont = BaseFont.createFont(
                "Amiri-Regular.ttf",
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED,
                true,
                fontBytes,
                null
        );
        Font arabicFont = new Font(baseFont, 16);

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document,
                new FileOutputStream("target/arabic-test.pdf"));

        document.open();
        PdfPTable table = new PdfPTable(1);

        PdfPCell cell = new PdfPCell(
                new Phrase("تقرير الانتداب - 456484", arabicFont)
        );

        cell.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

        table.addCell(cell);

        document.add(table);
        document.close();
    }
}

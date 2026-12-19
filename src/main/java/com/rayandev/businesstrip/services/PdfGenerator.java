package com.rayandev.businesstrip.services;

import org.openpdf.text.*;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PdfGenerator {


    public void addReportHeader(Document document, BaseFont boldFont, String title) {
        Font titleFont = new Font(boldFont, 20);

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell(
                new Phrase(title, titleFont)
        );

        cell.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingBottom(15);

        table.addCell(cell);
        document.add(table);
    }

    public BaseFont loadFont(String fontName) throws IOException {
        ClassPathResource resource =
                new ClassPathResource("fonts/" + fontName);

        return BaseFont.createFont(
                fontName,
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED,
                true,
                resource.getContentAsByteArray(),
                null
        );
    }

    public PdfPCell createCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));

        cell.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(8);

        return cell;
    }
}
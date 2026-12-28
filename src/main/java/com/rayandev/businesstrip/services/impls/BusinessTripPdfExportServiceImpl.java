package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.businessTripDto.BusinessTripResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeesAssignedToTripDto;
import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.excpetions.BusinessTripNotCompletedException;
import com.rayandev.businesstrip.excpetions.PdfGenerationException;
import com.rayandev.businesstrip.services.BusinessTripPdfExportService;
import com.rayandev.businesstrip.services.TripAssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessTripPdfExportServiceImpl implements BusinessTripPdfExportService {

    private final TripAssignmentService tripAssignmentService;
    private final PdfGenerator pdfGenerator;

    @Override
    public byte[] exportBusinessTrip(UUID tripId) {
        EmployeesAssignedToTripDto employeesAssignedToTrip = tripAssignmentService.findEmployeesByBusinessTripId(tripId);

        BusinessTripResponseDto businessTrip = employeesAssignedToTrip.getBusinessTripResponseDto();

        List<EmployeeResponseDto> employees = employeesAssignedToTrip.getEmployees();

        if (businessTrip.getStatus() != BusinessTripStatusEnum.COMPLETED) {
            throw new BusinessTripNotCompletedException(
                    "Only completed business trips can be exported as PDF."
            );
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (Document document = new Document(PageSize.A4)) {

            PdfWriter.getInstance(document, outputStream);
            document.open();

            BaseFont regularFont = pdfGenerator.loadFont("Amiri-Regular.ttf");
            BaseFont boldFont = pdfGenerator.loadFont("Amiri-Bold.ttf");

            pdfGenerator.addReportHeader(
                    document,
                    boldFont,
                    "تقرير الانتداب"
            );

            addTripInformation(
                    document,
                    businessTrip,
                    employees.size(),
                    regularFont,
                    boldFont
            );

            addEmployeesTable(
                    document,
                    employees,
                    regularFont,
                    boldFont
            );

        } catch (IOException e) {
            throw new PdfGenerationException("Failed to generate PDF", e);
        }

        log.info("Business trip PDF report generated: tripId={}, employeeCount={}", tripId, employees.size());
        return outputStream.toByteArray();
    }

    private void addTripInformation(
            Document document,
            BusinessTripResponseDto businessTrip,
            int employeeCount,
            BaseFont regularBaseFont,
            BaseFont boldBaseFont
    ) {
        Font regularFont = new Font(regularBaseFont, 14);
        Font boldFont = new Font(boldBaseFont, 14);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        table.setSpacingAfter(20);

        long duration = ChronoUnit.DAYS.between(
                businessTrip.getActualStartDate(),
                businessTrip.getActualEndDate()
        ) + 1;

        String tripType = switch (businessTrip.getType()) {
            case DOMESTIC -> "داخلي";
            case INTERNATIONAL -> "خارجي";
        };

        table.addCell(pdfGenerator.createCell("رقم القرار", boldFont));
        table.addCell(pdfGenerator.createCell(
                businessTrip.getDecisionNumber(), regularFont));

        table.addCell(pdfGenerator.createCell("اسم الانتداب", boldFont));
        table.addCell(pdfGenerator.createCell(
                businessTrip.getName(), regularFont));

        table.addCell(pdfGenerator.createCell("الوجهة", boldFont));
        table.addCell(pdfGenerator.createCell(
                businessTrip.getDestination(), regularFont));

        table.addCell(pdfGenerator.createCell("نوع الانتداب", boldFont));
        table.addCell(pdfGenerator.createCell(tripType, regularFont));

        table.addCell(pdfGenerator.createCell("تاريخ البداية الفعلي", boldFont));
        table.addCell(pdfGenerator.createCell(
                businessTrip.getActualStartDate().toString(), regularFont));

        table.addCell(pdfGenerator.createCell("تاريخ النهاية الفعلي", boldFont));
        table.addCell(pdfGenerator.createCell(
                businessTrip.getActualEndDate().toString(), regularFont));

        table.addCell(pdfGenerator.createCell("عدد الأيام", boldFont));
        table.addCell(pdfGenerator.createCell(
                String.valueOf(duration), regularFont));

        table.addCell(pdfGenerator.createCell("عدد الموظفين", boldFont));
        table.addCell(pdfGenerator.createCell(
                String.valueOf(employeeCount), regularFont));

        document.add(table);
    }

    private void addEmployeesTable(
            Document document,
            List<EmployeeResponseDto> employees,
            BaseFont regularBaseFont,
            BaseFont boldBaseFont
    ) {
        Font regularFont = new Font(regularBaseFont, 14);
        Font boldFont = new Font(boldBaseFont, 14);

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        table.setWidths(new float[]{6, 3, 1});

        table.addCell(pdfGenerator.createCell("م", boldFont));
        table.addCell(pdfGenerator.createCell("الرقم الوظيفي", boldFont));
        table.addCell(pdfGenerator.createCell("اسم الموظف", boldFont));

        table.setHeaderRows(1);

        int sequence = 1;

        for (EmployeeResponseDto employee : employees) {
            String fullName = employee.getFirstName()
                    + " " + employee.getLastName();

            table.addCell(pdfGenerator.createCell(
                    String.valueOf(sequence++), regularFont));

            table.addCell(pdfGenerator.createCell(
                    employee.getEmployeeNumber(), regularFont));

            table.addCell(pdfGenerator.createCell(
                    fullName, regularFont));
        }

        document.add(table);
    }
}
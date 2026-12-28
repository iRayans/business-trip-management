package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.employeeDto.reports.EmployeeTripReportDto;
import com.rayandev.businesstrip.dtos.employeeDto.reports.EmployeeTripReportRequestDto;
import com.rayandev.businesstrip.entites.enums.LocationTypeEnum;
import com.rayandev.businesstrip.exceptions.ResourceNotFoundException;
import com.rayandev.businesstrip.exceptions.PdfGenerationException;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.projections.EmployeeTripReportProjection;
import com.rayandev.businesstrip.services.EmployeeTripPdfExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeTripPdfExportServiceImpl implements EmployeeTripPdfExportService {
    private final EmployeeRepository employeeRepository;
    private final PdfGenerator pdf;

    @Override
    public byte[] export(EmployeeTripReportRequestDto request) {
        Integer year = request.year();
        List<UUID> ids = request.employeeIds().stream().distinct().toList();

        LocalDate start = LocalDate.of(year == null ? 1 : year, 1, 1);
        LocalDate end = LocalDate.of(year == null ? 9999 : year, 12, 31);

        var grouped = employeeRepository.findEmployeeTripReport(ids, start, end)
                .stream().collect(Collectors.groupingBy(EmployeeTripReportProjection::getEmployeeId));

        List<EmployeeTripReportDto> reports = ids.stream().map(id -> {
            var rows = grouped.get(id);
            if (rows == null) throw new ResourceNotFoundException("Employee not found: " + id);
            return EmployeeTripReportCalculator.calculate(rows, year, request.type());
        }).toList();

        byte[] report = render(reports, year, request.type());
        log.info("Employee trip PDF report generated: employeeCount={}, year={}, type={}",
                reports.size(), year, request.type());
        return report;
    }

    private byte[] render(List<EmployeeTripReportDto> reports, Integer year, LocationTypeEnum type) {
        var output = new ByteArrayOutputStream();
        try (Document doc = new Document(PageSize.A4.rotate())) {
            var regular = new Font(pdf.loadFont("Amiri-Regular.ttf"), 13);
            var bold = pdf.loadFont("Amiri-Bold.ttf");
            var heading = new Font(bold, 13);
            PdfWriter.getInstance(doc, output);
            doc.open();
            for (int i = 0; i < reports.size(); i++) {
                if (i > 0) doc.newPage();
                var report = reports.get(i);
                pdf.addReportHeader(doc, bold, "تقرير انتدابات الموظف");
                var summary = table(2, 2, 2, 4);
                row(summary, heading, "اسم الموظف", "الرقم الوظيفي", "السنة", "نوع الانتداب");
                row(summary, regular, report.name(), report.number(),
                        year == null ? "جميع السنوات" : year.toString(), label(type));
                doc.add(summary);

                var trips = table(1, 2, 2, 1.5f, 2, 3, 2);
                row(trips, heading, "رقم القرار", "اسم الانتداب", "الوجهة", "النوع",
                        year == null ? "البداية الفعلية" : "من (ضمن السنة)",
                        year == null ? "النهاية الفعلية" : "إلى (ضمن السنة)", "الأيام");
                trips.setHeaderRows(1);
                if (report.trips().isEmpty()) {
                    var empty = pdf.createCell("لا توجد انتدابات مطابقة", regular);
                    empty.setColspan(7);
                    trips.addCell(empty);
                }
                for (var trip : report.trips()) {
                    row(trips, regular, trip.decision(), trip.name(), trip.destination(),
                            label(trip.type()), trip.start().toString(), trip.end().toString(),
                            Long.toString(trip.days()));
                }
                doc.add(trips);
                var totals = table(1, 1);
                row(totals, heading, "عدد الانتدابات المعروضة", "مجموع أيام الانتدابات المعروضة");
                row(totals, regular, Integer.toString(report.trips().size()),
                        Long.toString(report.displayedDays()));
                doc.add(totals);

                var balance = table(2, 3, 1);
                row(balance, heading, "السنة", "الأيام المستهلكة لجميع الإنتدابات", "الرصيد المتبقي");
                balance.setHeaderRows(1);
                report.annualUsage().forEach((y, days) -> row(balance, regular,
                        y.toString(), days.toString(), Long.toString(report.remaining().get(y))));
                doc.add(balance);
            }
        } catch (IOException | DocumentException ex) {
            throw new PdfGenerationException("Failed to create employee trip report", ex);
        }
        return output.toByteArray();
    }

    private PdfPTable table(float... widths) {
        var table = new PdfPTable(widths.length);
        table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
        table.setWidths(widths);
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        return table;
    }

    private void row(PdfPTable table, Font font, String... values) {
        for (String value : values) table.addCell(pdf.createCell(value, font));
    }

    private String label(LocationTypeEnum type) {
        if (type == null) return "الكل";
        return switch (type) {
            case INTERNATIONAL -> "خارجي";
            case DOMESTIC -> "داخلي";
        };
    }
}

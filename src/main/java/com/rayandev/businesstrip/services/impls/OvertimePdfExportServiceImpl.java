package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeFilterDto;
import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeResponseDto;
import com.rayandev.businesstrip.excpetions.PdfGenerationException;
import com.rayandev.businesstrip.services.OvertimePdfExportService;
import com.rayandev.businesstrip.services.OvertimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OvertimePdfExportServiceImpl implements OvertimePdfExportService {

    private final OvertimeService overtimeService;
    private final PdfGenerator pdf;

    private record EmployeeYear(UUID employeeId, int year) {
    }

    private Map<EmployeeYear, List<OvertimeResponseDto>> group(
            List<OvertimeResponseDto> entries
    ) {
        return entries.stream()
                .collect(Collectors.groupingBy(
                        row -> new EmployeeYear(
                                row.getEmployeeId(),
                                row.getYear()
                        )
                ));
    }

    private TreeSet<Integer> months(List<OvertimeResponseDto> rows) {
        return rows.stream()
                .map(OvertimeResponseDto::getMonth)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    @Override
    public byte[] export(OvertimeFilterDto filter) {

        List<OvertimeResponseDto> entries = overtimeService
                .search(filter, Pageable.unpaged())
                .getContent();

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (Document doc = new Document(PageSize.A4.rotate())) {

            var bold = pdf.loadFont("Amiri-Bold.ttf");

            Font heading = new Font(bold, 14);

            Font regular = new Font(
                    pdf.loadFont("Amiri-Regular.ttf"),
                    13
            );

            PdfWriter.getInstance(doc, output);
            doc.open();

            pdf.addReportHeader(
                    doc,
                    bold,
                    "تقرير خارج الدوام"
            );

            PdfPTable table = new PdfPTable(5);

            table.setWidthPercentage(100);
            table.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);
            table.setWidths(new float[]{13, 35, 11, 24, 17});

            String[] headers = {
                    "الرقم الوظيفي",
                    "اسم الموظف",
                    "السنة",
                    "الأشهر",
                    "عدد الأشهر"
            };

            for (String label : headers) {
                table.addCell(pdf.createCell(label, heading));
            }

            table.setHeaderRows(1);

            Map<EmployeeYear, List<OvertimeResponseDto>> grouped =
                    group(entries);

            List<List<OvertimeResponseDto>> groups =
                    grouped.values().stream()
                            .sorted(
                                    Comparator.comparing(
                                            (List<OvertimeResponseDto> rows) ->
                                                    rows.getFirst().getEmployeeNumber()
                                    ).thenComparing(
                                            rows -> rows.getFirst().getYear(),
                                            Comparator.reverseOrder()
                                    )
                            )
                            .toList();

            int total = 0;

            for (List<OvertimeResponseDto> rows : groups) {

                OvertimeResponseDto employee = rows.getFirst();

                TreeSet<Integer> distinctMonths = months(rows);

                String names = distinctMonths.stream()
                        .map(month -> Month.of(month)
                                .getDisplayName(
                                        TextStyle.FULL,
                                        Locale.forLanguageTag("ar-SA")
                                )
                        )
                        .collect(Collectors.joining("، "));

                table.addCell(pdf.createCell(
                        employee.getEmployeeNumber(),
                        regular
                ));

                table.addCell(pdf.createCell(
                        employee.getEmployeeName(),
                        regular
                ));

                table.addCell(pdf.createCell(
                        String.valueOf(employee.getYear()),
                        regular
                ));

                table.addCell(pdf.createCell(
                        names,
                        regular
                ));

                table.addCell(pdf.createCell(
                        String.valueOf(distinctMonths.size()),
                        heading
                ));

                total += distinctMonths.size();
            }

            long employeeCount = grouped.keySet().stream()
                    .map(EmployeeYear::employeeId)
                    .distinct()
                    .count();

            String summaryText = entries.isEmpty()
                    ? "لا توجد سجلات مطابقة"
                    : "عدد الموظفين: " + employeeCount
                    + "    |    مجموع أشهر الموظفين: " + total;

            var summary = pdf.createCell(summaryText, heading);

            summary.setColspan(5);

            table.addCell(summary);

            doc.add(table);

        } catch (IOException | DocumentException e) {

            throw new PdfGenerationException(
                    "Failed to generate overtime PDF",
                    e
            );
        }

        log.info("Overtime PDF report generated: entryCount={}", entries.size());
        return output.toByteArray();
    }
}
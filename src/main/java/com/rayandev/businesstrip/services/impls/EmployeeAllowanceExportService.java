package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.dashboardDto.EmployeeAllowanceOverviewResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeAllowanceExportService {
    private final EmployeeAllowanceService employeeAllowanceService;

    private static String ARABIC_IS_ACTIVE = "نشط";
    private static String ARABIC_IS_NOT_ACTIVE = "غير نشط";

    public byte[] exportAnnualAllowance(Integer year) {
        List<EmployeeAllowanceOverviewResponseDto> employeeAllowanceList =
                employeeAllowanceService
                        .getEmployeesAllowanceOverview(year, Pageable.unpaged())
                        .getContent();

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("الرصيد السنوي");
            sheet.setRightToLeft(true);
            sheet.createFreezePane(0, 1);

            // Create headers
            String[] headers = {
                    "الرقم الوظيفي",
                    "اسم الموظف",
                    "الحالة",
                    "الأيام المستهلكة",
                    "الأيام المتبقية"
            };

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create numeric styles
            CellStyle numericStyle = workbook.createCellStyle();
            numericStyle.setAlignment(HorizontalAlignment.CENTER);

            Font negativeFont = workbook.createFont();
            negativeFont.setColor(IndexedColors.RED.getIndex());

            CellStyle negativeStyle = workbook.createCellStyle();
            negativeStyle.cloneStyleFrom(numericStyle);
            negativeStyle.setFont(negativeFont);

            // Populate employee rows
            int rowIndex = 1;

            for (EmployeeAllowanceOverviewResponseDto employee : employeeAllowanceList) {
                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(employee.employeeNumber());
                row.createCell(1).setCellValue(employee.firstName() + " " + employee.lastName());
                row.createCell(2).setCellValue(employee.isActive()
                        ? ARABIC_IS_ACTIVE : ARABIC_IS_NOT_ACTIVE);

                Cell consumedCell = row.createCell(3);
                consumedCell.setCellValue(employee.consumedDays());
                consumedCell.setCellStyle(numericStyle);

                Cell remainingCell = row.createCell(4);
                remainingCell.setCellValue(employee.remainingDays());
                remainingCell.setCellStyle(
                        employee.remainingDays() < 0 ? negativeStyle : numericStyle
                );
            }

            // Adjust column widths
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Convert workbook into bytes
            workbook.write(outputStream);
            log.info("Annual allowance Excel report generated: year={}, employeeCount={}",
                    year, employeeAllowanceList.size());
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to export annual allowance", e);
        }
    }
}

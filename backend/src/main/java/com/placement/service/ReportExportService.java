package com.placement.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.placement.dto.AnalyticsDtos;
import com.placement.entity.PlacementResult;
import com.placement.entity.Student;
import com.placement.entity.enums.PlacementStatus;
import com.placement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public byte[] exportStudentsExcel(Long departmentId, Integer graduationYear, PlacementStatus status, String search) {
        List<Student> students = studentRepository.searchStudentsForExport(departmentId, graduationYear, status, search);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Student Records");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] headers = {
                    "Register No", "Name", "Email", "Phone", "Department",
                    "Year", "CGPA", "10th %", "12th %", "Backlogs",
                    "Batch", "Status", "Skills"
            };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Student s : students) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(s.getRegisterNumber());
                row.createCell(1).setCellValue(s.getName());
                row.createCell(2).setCellValue(s.getEmail());
                row.createCell(3).setCellValue(s.getPhone());
                row.createCell(4).setCellValue(s.getDepartment().getCode());
                row.createCell(5).setCellValue(s.getYearOfStudy());
                row.createCell(6).setCellValue(s.getCgpa().doubleValue());
                row.createCell(7).setCellValue(s.getTenthPercentage().doubleValue());
                row.createCell(8).setCellValue(s.getTwelfthPercentage().doubleValue());
                row.createCell(9).setCellValue(s.getBacklogCount());
                row.createCell(10).setCellValue(s.getGraduationYear());
                row.createCell(11).setCellValue(s.getPlacementStatus().name());
                row.createCell(12).setCellValue(s.getSkills() != null ? s.getSkills() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel export", e);
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportStudentsPdf(Long departmentId, Integer graduationYear, PlacementStatus status, String search) {
        List<Student> students = studentRepository.searchStudentsForExport(departmentId, graduationYear, status, search);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 24, 24, 30, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(30, 58, 138));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Paragraph title = new Paragraph("Student Placement Records Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            Paragraph subtitle = new Paragraph("Generated on " + LocalDate.now() + " | Total Records: " + students.size(), subFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(14);
            doc.add(subtitle);

            PdfPTable table = new PdfPTable(new float[]{1.4f, 1.8f, 2.2f, 0.9f, 0.8f, 0.8f, 0.8f, 0.8f, 1.1f});
            table.setWidthPercentage(100);

            String[] cols = {"Reg No", "Name", "Email", "Dept", "CGPA", "10th%", "12th%", "Backlogs", "Status"};
            for (String col : cols) {
                addHeaderCell(table, col);
            }

            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            for (Student s : students) {
                table.addCell(new Phrase(s.getRegisterNumber(), cellFont));
                table.addCell(new Phrase(s.getName(), cellFont));
                table.addCell(new Phrase(s.getEmail(), cellFont));
                table.addCell(new Phrase(s.getDepartment().getCode(), cellFont));
                table.addCell(new Phrase(s.getCgpa().toString(), cellFont));
                table.addCell(new Phrase(s.getTenthPercentage().toString(), cellFont));
                table.addCell(new Phrase(s.getTwelfthPercentage().toString(), cellFont));
                table.addCell(new Phrase(String.valueOf(s.getBacklogCount()), cellFont));
                table.addCell(new Phrase(s.getPlacementStatus().name(), cellFont));
            }

            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Student PDF report", e);
        }
    }

    public byte[] exportPlacementAnalyticsExcel(AnalyticsDtos.DashboardSummary summary) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Sheet deptSheet = workbook.createSheet("Department Report");
            String[] dCols = {"Code", "Department", "Total", "Eligible", "Placed", "Unplaced", "Placement %", "Offers", "Avg LPA", "Max LPA"};
            Row dHeader = deptSheet.createRow(0);
            for (int i = 0; i < dCols.length; i++) {
                org.apache.poi.ss.usermodel.Cell c = dHeader.createCell(i);
                c.setCellValue(dCols[i]);
                c.setCellStyle(headerStyle);
            }
            int r = 1;
            for (AnalyticsDtos.DepartmentStat ds : summary.getDepartmentStats()) {
                Row row = deptSheet.createRow(r++);
                row.createCell(0).setCellValue(ds.getDepartmentCode());
                row.createCell(1).setCellValue(ds.getDepartmentName());
                row.createCell(2).setCellValue(ds.getTotalStudents());
                row.createCell(3).setCellValue(ds.getEligibleStudents());
                row.createCell(4).setCellValue(ds.getPlacedStudents());
                row.createCell(5).setCellValue(ds.getUnplacedStudents());
                row.createCell(6).setCellValue(ds.getPlacementPercentage());
                row.createCell(7).setCellValue(ds.getTotalOffers());
                row.createCell(8).setCellValue(ds.getAveragePackageLpa().doubleValue());
                row.createCell(9).setCellValue(ds.getHighestPackageLpa().doubleValue());
            }
            for (int i = 0; i < dCols.length; i++) deptSheet.autoSizeColumn(i);

            Sheet yearSheet = workbook.createSheet("Academic Year Report");
            String[] yCols = {"Academic Year", "Drives", "Applications", "Offers", "Placed Students", "Avg LPA", "Max LPA"};
            Row yHeader = yearSheet.createRow(0);
            for (int i = 0; i < yCols.length; i++) {
                org.apache.poi.ss.usermodel.Cell c = yHeader.createCell(i);
                c.setCellValue(yCols[i]);
                c.setCellStyle(headerStyle);
            }
            r = 1;
            for (AnalyticsDtos.YearlyStat ys : summary.getYearlyStats()) {
                Row row = yearSheet.createRow(r++);
                row.createCell(0).setCellValue(ys.getAcademicYear());
                row.createCell(1).setCellValue(ys.getDrivesCount());
                row.createCell(2).setCellValue(ys.getApplicationsCount());
                row.createCell(3).setCellValue(ys.getOffersCount());
                row.createCell(4).setCellValue(ys.getPlacedStudentsCount());
                row.createCell(5).setCellValue(ys.getAveragePackageLpa().doubleValue());
                row.createCell(6).setCellValue(ys.getHighestPackageLpa().doubleValue());
            }
            for (int i = 0; i < yCols.length; i++) yearSheet.autoSizeColumn(i);

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Placement Analytics Excel", e);
        }
    }

    public byte[] exportPlacementAnalyticsPdf(AnalyticsDtos.DashboardSummary summary) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 30, 30, 32, 30);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17, new Color(30, 58, 138));
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(109, 40, 217));
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            Paragraph title = new Paragraph("Campus Placement Summary & Analytics Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            Paragraph dateP = new Paragraph("Generated on: " + LocalDate.now(), normalFont);
            dateP.setAlignment(Element.ALIGN_CENTER);
            dateP.setSpacingAfter(14);
            doc.add(dateP);

            Paragraph kpiTitle = new Paragraph("Executive Overview", sectionFont);
            kpiTitle.setSpacingAfter(6);
            doc.add(kpiTitle);

            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(14);
            addKpiCell(kpiTable, "Total Students", String.valueOf(summary.getTotalStudents()));
            addKpiCell(kpiTable, "Placed Students", String.valueOf(summary.getPlacedStudents()));
            addKpiCell(kpiTable, "Placement Rate", summary.getPlacementPercentage() + "%");
            addKpiCell(kpiTable, "Total Offers", String.valueOf(summary.getTotalOffers()));
            addKpiCell(kpiTable, "Eligible Students", String.valueOf(summary.getEligibleStudents()));
            addKpiCell(kpiTable, "Total Companies", String.valueOf(summary.getTotalCompanies()));
            addKpiCell(kpiTable, "Avg Package", summary.getAveragePackageLpa() + " LPA");
            addKpiCell(kpiTable, "Highest Package", summary.getHighestPackageLpa() + " LPA");
            doc.add(kpiTable);

            Paragraph deptTitle = new Paragraph("Department-wise Placement Statistics", sectionFont);
            deptTitle.setSpacingAfter(6);
            doc.add(deptTitle);

            PdfPTable deptTable = new PdfPTable(new float[]{1f, 2.3f, 0.9f, 0.9f, 1.1f, 0.9f, 1f});
            deptTable.setWidthPercentage(100);
            deptTable.setSpacingAfter(14);
            for (String col : List.of("Dept", "Department Name", "Total", "Placed", "Rate %", "Offers", "Max LPA")) {
                addHeaderCell(deptTable, col);
            }
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            for (AnalyticsDtos.DepartmentStat ds : summary.getDepartmentStats()) {
                deptTable.addCell(new Phrase(ds.getDepartmentCode(), cellFont));
                deptTable.addCell(new Phrase(ds.getDepartmentName(), cellFont));
                deptTable.addCell(new Phrase(String.valueOf(ds.getTotalStudents()), cellFont));
                deptTable.addCell(new Phrase(String.valueOf(ds.getPlacedStudents()), cellFont));
                deptTable.addCell(new Phrase(ds.getPlacementPercentage() + "%", cellFont));
                deptTable.addCell(new Phrase(String.valueOf(ds.getTotalOffers()), cellFont));
                deptTable.addCell(new Phrase(ds.getHighestPackageLpa().toString(), cellFont));
            }
            doc.add(deptTable);

            Paragraph yearTitle = new Paragraph("Academic Year-wise Placement Report", sectionFont);
            yearTitle.setSpacingAfter(6);
            doc.add(yearTitle);

            PdfPTable yearTable = new PdfPTable(new float[]{1.5f, 1f, 1.2f, 1f, 1.2f, 1.1f});
            yearTable.setWidthPercentage(100);
            for (String col : List.of("Academic Year", "Drives", "Applications", "Offers", "Avg LPA", "Max LPA")) {
                addHeaderCell(yearTable, col);
            }
            for (AnalyticsDtos.YearlyStat ys : summary.getYearlyStats()) {
                yearTable.addCell(new Phrase(ys.getAcademicYear(), cellFont));
                yearTable.addCell(new Phrase(String.valueOf(ys.getDrivesCount()), cellFont));
                yearTable.addCell(new Phrase(String.valueOf(ys.getApplicationsCount()), cellFont));
                yearTable.addCell(new Phrase(String.valueOf(ys.getOffersCount()), cellFont));
                yearTable.addCell(new Phrase(ys.getAveragePackageLpa().toString(), cellFont));
                yearTable.addCell(new Phrase(ys.getHighestPackageLpa().toString(), cellFont));
            }
            doc.add(yearTable);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Placement Analytics PDF", e);
        }
    }

    public byte[] generateOfferLetterPdf(PlacementResult result) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 48, 48, 54, 48);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(30, 58, 138));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(109, 40, 217));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);

            Paragraph companyTitle = new Paragraph(result.getCompany().getName().toUpperCase(), headerFont);
            companyTitle.setAlignment(Element.ALIGN_CENTER);
            doc.add(companyTitle);

            Paragraph offerSubtitle = new Paragraph("PROVISIONAL CAMPUS PLACEMENT OFFER LETTER", subFont);
            offerSubtitle.setAlignment(Element.ALIGN_CENTER);
            offerSubtitle.setSpacingAfter(24);
            doc.add(offerSubtitle);

            doc.add(new Paragraph("Date: " + result.getSelectedAt(), bodyFont));
            doc.add(new Paragraph("Offer Reference: PL-" + result.getId() + "-" + result.getDrive().getAcademicYear(), bodyFont));
            doc.add(new Paragraph("\nDear " + result.getStudent().getName() + " (" + result.getStudent().getRegisterNumber() + "),", boldFont));

            Paragraph body1 = new Paragraph(
                    "\nCongratulations! Following your participation in the campus recruitment drive \""
                            + result.getDrive().getDriveName() + "\" (" + result.getDrive().getAcademicYear()
                            + "), we are pleased to offer you the position of " + result.getJobRole()
                            + " at " + result.getCompany().getName() + ".",
                    bodyFont);
            body1.setSpacingAfter(12);
            doc.add(body1);

            PdfPTable details = new PdfPTable(2);
            details.setWidthPercentage(100);
            details.setSpacingAfter(16);
            addOfferRow(details, "Student Name", result.getStudent().getName());
            addOfferRow(details, "Register Number", result.getStudent().getRegisterNumber());
            addOfferRow(details, "Department", result.getStudent().getDepartment().getName());
            addOfferRow(details, "Role Offered", result.getJobRole());
            addOfferRow(details, "Annual Compensation (CTC)", result.getPackageLpa() + " LPA");
            addOfferRow(details, "Work Location", result.getCompany().getJobLocation());
            addOfferRow(details, "Offer Status", result.getOfferStatus().name());
            doc.add(details);

            doc.add(new Paragraph(
                    "Please coordinate with the Training & Placement Cell regarding joining formalities and documentation.",
                    bodyFont));
            doc.add(new Paragraph("\nAuthorized Signatory\nTraining & Placement Office / HR Partner", boldFont));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Offer Letter PDF", e);
        }
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
        cell.setBackgroundColor(new Color(30, 58, 138));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void addKpiCell(PdfPTable table, String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(8);
        cell.setBackgroundColor(new Color(248, 250, 252));
        cell.addElement(new Phrase(label, FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY)));
        cell.addElement(new Phrase(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(30, 58, 138))));
        table.addCell(cell);
    }

    private void addOfferRow(PdfPTable table, String key, String val) {
        PdfPCell kCell = new PdfPCell(new Phrase(key, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY)));
        kCell.setBackgroundColor(new Color(241, 245, 249));
        kCell.setPadding(6);
        PdfPCell vCell = new PdfPCell(new Phrase(val != null ? val : "-", FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK)));
        vCell.setPadding(6);
        table.addCell(kCell);
        table.addCell(vCell);
    }
}

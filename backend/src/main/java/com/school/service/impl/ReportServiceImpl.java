package com.school.service.impl;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.school.entity.Student;
import com.school.entity.SchoolClass;
import com.school.entity.Section;
import com.school.entity.Attendance;
import com.school.entity.Exam;
import com.school.entity.Marks;
import com.school.entity.Payment;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.AttendanceRepository;
import com.school.repository.StudentRepository;
import com.school.repository.MarksRepository;
import com.school.repository.PaymentRepository;
import com.school.repository.SchoolClassRepository;
import com.school.repository.SectionRepository;
import com.school.repository.ExamRepository;
import com.school.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final MarksRepository marksRepository;
    private final PaymentRepository paymentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final ExamRepository examRepository;

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportAttendanceExcel(Long classId, Long sectionId, LocalDate startDate, LocalDate endDate) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Attendance Report");

            // Header Font & Style
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);

            // Columns
            String[] columns = {"Roll Number", "Student Name", "Admission Number", "Class", "Section", "Date", "Status"};
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < columns.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(columns[col]);
                cell.setCellStyle(headerCellStyle);
            }

            // Fetch students & attendance records
            List<Student> students = studentRepository.findAll().stream()
                    .filter(s -> s.getSchoolClass() != null && s.getSchoolClass().getId().equals(classId) &&
                                 s.getSection() != null && s.getSection().getId().equals(sectionId))
                    .collect(Collectors.toList());

            int rowIdx = 1;
            for (Student student : students) {
                List<Attendance> attendanceList = attendanceRepository.findByStudentIdAndDateBetween(student.getId(), startDate, endDate);
                for (Attendance att : attendanceList) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(student.getRollNumber() != null ? student.getRollNumber() : "N/A");
                    row.createCell(1).setCellValue(student.getFirstName() + " " + student.getLastName());
                    row.createCell(2).setCellValue(student.getAdmissionNumber());
                    row.createCell(3).setCellValue(schoolClass.getName());
                    row.createCell(4).setCellValue(section.getName());
                    row.createCell(5).setCellValue(att.getDate().toString());
                    row.createCell(6).setCellValue(att.getStatus().name());
                }
            }

            // Auto-size columns
            for (int col = 0; col < columns.length; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            log.error("Failed to generate Attendance Excel Report", e);
            throw new RuntimeException("Error during excel report generation", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportAttendancePdf(Long classId, Long sectionId, LocalDate startDate, LocalDate endDate) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font styles
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font fontSubTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.GRAY);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            // Title
            Paragraph title = new Paragraph("STUDENT ATTENDANCE REPORT", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(2);
            document.add(title);

            Paragraph range = new Paragraph(String.format("Class: %s | Section: %s | Range: %s to %s", 
                    schoolClass.getName(), section.getName(), startDate, endDate), fontSubTitle);
            range.setAlignment(Element.ALIGN_CENTER);
            range.setSpacingAfter(20);
            document.add(range);

            // Table setup
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingAfter(15);

            String[] headers = {"Roll No", "Student Name", "Admission No", "Date", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setBackgroundColor(new Color(0, 51, 102));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            List<Student> students = studentRepository.findAll().stream()
                    .filter(s -> s.getSchoolClass() != null && s.getSchoolClass().getId().equals(classId) &&
                                 s.getSection() != null && s.getSection().getId().equals(sectionId))
                    .collect(Collectors.toList());

            for (Student s : students) {
                List<Attendance> attendanceList = attendanceRepository.findByStudentIdAndDateBetween(s.getId(), startDate, endDate);
                for (Attendance att : attendanceList) {
                    table.addCell(new PdfPCell(new Phrase(s.getRollNumber() != null ? s.getRollNumber() : "-", fontBody)));
                    table.addCell(new PdfPCell(new Phrase(s.getFirstName() + " " + s.getLastName(), fontBody)));
                    table.addCell(new PdfPCell(new Phrase(s.getAdmissionNumber(), fontBody)));
                    table.addCell(new PdfPCell(new Phrase(att.getDate().toString(), fontBody)));
                    
                    PdfPCell statusCell = new PdfPCell(new Phrase(att.getStatus().name(), fontBody));
                    if (att.getStatus().name().equals("PRESENT")) {
                        statusCell.setPhrase(new Phrase("PRESENT", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, new Color(0, 153, 76))));
                    } else {
                        statusCell.setPhrase(new Phrase(att.getStatus().name(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.RED)));
                    }
                    table.addCell(statusCell);
                }
            }

            document.add(table);
            document.close();
        } catch (Exception ex) {
            log.error("Failed to generate Attendance PDF Report", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportMarksExcel(Long examId, Long classId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Marks Report");

            // Fonts & Styles
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);

            // Columns
            String[] columns = {"Roll Number", "Student Name", "Subject", "Max Marks", "Passing Marks", "Marks Obtained", "Pass Status"};
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < columns.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(columns[col]);
                cell.setCellStyle(headerCellStyle);
            }

            // Fetch Marks
            List<Marks> marksList = marksRepository.findByExamScheduleExamIdAndExamScheduleSchoolClassId(examId, classId);

            int rowIdx = 1;
            for (Marks m : marksList) {
                Row row = sheet.createRow(rowIdx++);
                Student student = m.getStudent();
                row.createCell(0).setCellValue(student.getRollNumber() != null ? student.getRollNumber() : "N/A");
                row.createCell(1).setCellValue(student.getFirstName() + " " + student.getLastName());
                row.createCell(2).setCellValue(m.getExamSchedule().getSubject().getName());
                row.createCell(3).setCellValue(m.getExamSchedule().getMaxMarks());
                row.createCell(4).setCellValue(m.getExamSchedule().getPassingMarks());
                row.createCell(5).setCellValue(m.getObtainedMarks().doubleValue());
                
                String passStatus = m.getObtainedMarks().compareTo(BigDecimal.valueOf(m.getExamSchedule().getPassingMarks())) >= 0 ? 
                        "PASS" : "FAIL";
                row.createCell(6).setCellValue(passStatus);
            }

            // Auto-size columns
            for (int col = 0; col < columns.length; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            log.error("Failed to generate Marks Excel Report", e);
            throw new RuntimeException("Error during excel report generation", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportMarksPdf(Long examId, Long classId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font styles
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font fontSubTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.GRAY);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            // Title
            Paragraph title = new Paragraph("STUDENT MARKS SHEET REPORT", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(2);
            document.add(title);

            Paragraph range = new Paragraph(String.format("Exam: %s | Class: %s", exam.getName(), schoolClass.getName()), fontSubTitle);
            range.setAlignment(Element.ALIGN_CENTER);
            range.setSpacingAfter(20);
            document.add(range);

            // Table setup
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setSpacingAfter(15);

            String[] headers = {"Roll No", "Student Name", "Subject", "Max Marks", "Passing", "Obtained", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setBackgroundColor(new Color(0, 51, 102));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            List<Marks> marksList = marksRepository.findByExamScheduleExamIdAndExamScheduleSchoolClassId(examId, classId);

            for (Marks m : marksList) {
                Student s = m.getStudent();
                table.addCell(new PdfPCell(new Phrase(s.getRollNumber() != null ? s.getRollNumber() : "-", fontBody)));
                table.addCell(new PdfPCell(new Phrase(s.getFirstName() + " " + s.getLastName(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(m.getExamSchedule().getSubject().getName(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(m.getExamSchedule().getMaxMarks().toString(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(m.getExamSchedule().getPassingMarks().toString(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(m.getObtainedMarks().toString(), fontBody)));

                String passStatus = m.getObtainedMarks().compareTo(BigDecimal.valueOf(m.getExamSchedule().getPassingMarks())) >= 0 ? 
                        "PASS" : "FAIL";
                PdfPCell statusCell = new PdfPCell(new Phrase(passStatus, fontBody));
                if (passStatus.equals("FAIL")) {
                    statusCell.setPhrase(new Phrase(passStatus, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.RED)));
                } else {
                    statusCell.setPhrase(new Phrase(passStatus, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, new Color(0, 153, 76))));
                }
                table.addCell(statusCell);
            }

            document.add(table);
            document.close();
        } catch (Exception ex) {
            log.error("Failed to generate Marks PDF Report", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportFeeCollectionExcel(LocalDate startDate, LocalDate endDate) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Fee Collections");

            // Fonts & Styles
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);

            // Columns
            String[] columns = {"Receipt Number", "Payment Date", "Student Name", "Admission No", "Fee Particulars", "Amount", "Mode", "Transaction ID"};
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < columns.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(columns[col]);
                cell.setCellStyle(headerCellStyle);
            }

            // Fetch payments
            List<Payment> payments = paymentRepository.findAll().stream()
                    .filter(p -> (p.getPaymentDate().toLocalDate().isAfter(startDate) || p.getPaymentDate().toLocalDate().isEqual(startDate)) &&
                                 (p.getPaymentDate().toLocalDate().isBefore(endDate) || p.getPaymentDate().toLocalDate().isEqual(endDate)))
                    .collect(Collectors.toList());

            int rowIdx = 1;
            BigDecimal totalCollection = BigDecimal.ZERO;
            for (Payment p : payments) {
                Row row = sheet.createRow(rowIdx++);
                Student student = p.getStudentFee().getStudent();
                row.createCell(0).setCellValue(p.getReceiptNumber());
                row.createCell(1).setCellValue(p.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                row.createCell(2).setCellValue(student.getFirstName() + " " + student.getLastName());
                row.createCell(3).setCellValue(student.getAdmissionNumber());
                row.createCell(4).setCellValue(p.getStudentFee().getFeeStructure().getFeeName());
                row.createCell(5).setCellValue(p.getAmount().doubleValue());
                row.createCell(6).setCellValue(p.getPaymentMode().name());
                row.createCell(7).setCellValue(p.getTransactionId() != null ? p.getTransactionId() : "N/A");

                totalCollection = totalCollection.add(p.getAmount());
            }

            // Add total row
            Row totalRow = sheet.createRow(rowIdx + 1);
            totalRow.createCell(4).setCellValue("Total Fee Collection:");
            totalRow.createCell(5).setCellValue(totalCollection.doubleValue());

            // Auto-size columns
            for (int col = 0; col < columns.length; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            log.error("Failed to generate Fee Collection Excel Report", e);
            throw new RuntimeException("Error during excel report generation", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportFeeCollectionPdf(LocalDate startDate, LocalDate endDate) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font styles
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font fontSubTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.GRAY);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            // Title
            Paragraph title = new Paragraph("FEE COLLECTION REPORT", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(2);
            document.add(title);

            Paragraph range = new Paragraph(String.format("Date Range: %s to %s", startDate, endDate), fontSubTitle);
            range.setAlignment(Element.ALIGN_CENTER);
            range.setSpacingAfter(20);
            document.add(range);

            // Table setup
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setSpacingAfter(15);

            String[] headers = {"Receipt No", "Date", "Student Name", "Fee Particulars", "Amount", "Mode", "Transaction ID"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setBackgroundColor(new Color(0, 102, 51));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            List<Payment> payments = paymentRepository.findAll().stream()
                    .filter(p -> (p.getPaymentDate().toLocalDate().isAfter(startDate) || p.getPaymentDate().toLocalDate().isEqual(startDate)) &&
                                 (p.getPaymentDate().toLocalDate().isBefore(endDate) || p.getPaymentDate().toLocalDate().isEqual(endDate)))
                    .collect(Collectors.toList());

            BigDecimal totalCollection = BigDecimal.ZERO;
            for (Payment p : payments) {
                Student student = p.getStudentFee().getStudent();
                table.addCell(new PdfPCell(new Phrase(p.getReceiptNumber(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(p.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), fontBody)));
                table.addCell(new PdfPCell(new Phrase(student.getFirstName() + " " + student.getLastName(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(p.getStudentFee().getFeeStructure().getFeeName(), fontBody)));
                table.addCell(new PdfPCell(new Phrase("$" + p.getAmount().toString(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(p.getPaymentMode().name(), fontBody)));
                table.addCell(new PdfPCell(new Phrase(p.getTransactionId() != null ? p.getTransactionId() : "-", fontBody)));

                totalCollection = totalCollection.add(p.getAmount());
            }

            document.add(table);

            // Add overall sum summary block
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(40);
            summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
            summary.addCell(new PdfPCell(new Phrase("Total Collected:", fontBody)));
            summary.addCell(new PdfPCell(new Phrase("$" + totalCollection.toString(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK))));
            
            for (int i = 0; i < summary.getRows().size(); i++) {
                for (PdfPCell cell : summary.getRow(i).getCells()) {
                    if (cell != null) cell.setBorder(Rectangle.NO_BORDER);
                }
            }

            document.add(summary);
            document.close();
        } catch (Exception ex) {
            log.error("Failed to generate Fee PDF Report", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}

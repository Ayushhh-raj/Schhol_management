package com.school.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.school.entity.*;
import com.school.dto.request.ReportCardRequest;
import com.school.dto.response.AttendancePercentageResponse;
import com.school.dto.response.ReportCardResponse;
import com.school.dto.response.SubjectMarkDetail;
import com.school.exception.BadRequestException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.AttendanceService;
import com.school.service.MarksService;
import com.school.service.ReportCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportCardServiceImpl implements ReportCardService {

    private final ReportCardRepository reportCardRepository;
    private final StudentRepository studentRepository;
    private final ExamRepository examRepository;
    private final MarksRepository marksRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final AttendanceService attendanceService;
    private final MarksService marksService;

    @Override
    @Transactional
    public ReportCardResponse generateReportCard(ReportCardRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + request.getExamId()));

        // Fetch marks entered for this student and exam
        List<Marks> marksList = marksRepository.findByStudentIdAndExamScheduleExamId(student.getId(), exam.getId());
        if (marksList.isEmpty()) {
            throw new BadRequestException("Cannot generate report card: No marks entries exist for this student in this exam.");
        }

        BigDecimal totalObtained = BigDecimal.ZERO;
        BigDecimal totalMax = BigDecimal.ZERO;
        boolean overallPass = true;

        for (Marks m : marksList) {
            totalObtained = totalObtained.add(m.getObtainedMarks());
            totalMax = totalMax.add(BigDecimal.valueOf(m.getExamSchedule().getMaxMarks()));

            // If obtained marks are below passing marks, fail in that subject
            if (m.getObtainedMarks().compareTo(BigDecimal.valueOf(m.getExamSchedule().getPassingMarks())) < 0) {
                overallPass = false;
            }
        }

        if (totalMax.compareTo(BigDecimal.ZERO) == 0) {
            throw new BadRequestException("Maximum marks aggregation cannot be zero.");
        }

        BigDecimal percentage = totalObtained.divide(totalMax, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        String finalGrade = marksService.calculateGrade(percentage.doubleValue());

        // Check if report card already exists
        Optional<ReportCard> existing = reportCardRepository.findByStudentIdAndExamId(student.getId(), exam.getId());
        ReportCard reportCard;

        if (existing.isPresent()) {
            reportCard = existing.get();
            reportCard.setTotalObtainedMarks(totalObtained);
            reportCard.setTotalMaxMarks(totalMax);
            reportCard.setPercentage(percentage.setScale(2, RoundingMode.HALF_UP));
            reportCard.setGrade(finalGrade);
            reportCard.setStatus(overallPass ? "PASS" : "FAIL");
            if (request.getPrincipalRemarks() != null) reportCard.setPrincipalRemarks(request.getPrincipalRemarks());
            if (request.getTeacherRemarks() != null) reportCard.setTeacherRemarks(request.getTeacherRemarks());
        } else {
            reportCard = ReportCard.builder()
                    .student(student)
                    .exam(exam)
                    .totalObtainedMarks(totalObtained)
                    .totalMaxMarks(totalMax)
                    .percentage(percentage.setScale(2, RoundingMode.HALF_UP))
                    .grade(finalGrade)
                    .status(overallPass ? "PASS" : "FAIL")
                    .principalRemarks(request.getPrincipalRemarks() != null ? request.getPrincipalRemarks() : "Good performance")
                    .teacherRemarks(request.getTeacherRemarks() != null ? request.getTeacherRemarks() : "Needs steady efforts")
                    .build();
        }

        ReportCard saved = reportCardRepository.save(reportCard);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportCardResponse getReportCardById(Long id) {
        ReportCard rc = reportCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report card not found with id: " + id));
        return mapToResponse(rc);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportCardResponse getReportCardByStudentAndExam(Long studentId, Long examId) {
        ReportCard rc = reportCardRepository.findByStudentIdAndExamId(studentId, examId)
                .orElseThrow(() -> new ResourceNotFoundException("Report card not found for student " + studentId + " and exam " + examId));
        return mapToResponse(rc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportCardResponse> getReportCardsByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }
        return reportCardRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream generateReportCardPdf(Long id) {
        ReportCard rc = reportCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report card not found"));

        ReportCardResponse response = mapToResponse(rc);
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts configuration
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.DARK_GRAY);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
            Font fontSubTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.GRAY);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

            // Title
            Paragraph title = new Paragraph("SMART SCHOOL MANAGEMENT SYSTEM", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);

            Paragraph reportCardLabel = new Paragraph("REPORT CARD - " + response.getExamName().toUpperCase(), fontSubTitle);
            reportCardLabel.setAlignment(Element.ALIGN_CENTER);
            reportCardLabel.setSpacingAfter(20);
            document.add(reportCardLabel);

            // Student Info Block
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(20);

            infoTable.addCell(new PdfPCell(new Phrase("Student Name: " + response.getStudentName(), fontBold)));
            infoTable.addCell(new PdfPCell(new Phrase("Admission Number: " + response.getAdmissionNumber(), fontBold)));
            infoTable.addCell(new PdfPCell(new Phrase("Class / Section: " + response.getClassName() + " - " + response.getSectionName(), fontBody)));
            infoTable.addCell(new PdfPCell(new Phrase("Roll Number: " + response.getRollNumber(), fontBody)));
            infoTable.addCell(new PdfPCell(new Phrase("Attendance Rate: " + response.getAttendancePercentage() + "%", fontBody)));
            infoTable.addCell(new PdfPCell(new Phrase("Result Status: " + response.getPassStatus(), fontBold)));

            // Clean borders for info block
            for (int i = 0; i < infoTable.getRows().size(); i++) {
                for (PdfPCell cell : infoTable.getRow(i).getCells()) {
                    if (cell != null) cell.setBorder(Rectangle.NO_BORDER);
                }
            }
            document.add(infoTable);

            // Marks Details Table
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingAfter(20);

            // Table headers
            String[] headers = {"Subject", "Max Marks", "Passing Marks", "Marks Obtained", "Grade", "Status"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, fontHeader));
                cell.setBackgroundColor(new Color(0, 51, 102)); // Navy Blue
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            // Fill rows
            for (SubjectMarkDetail detail : response.getMarksDetails()) {
                table.addCell(new PdfPCell(new Phrase(detail.getSubjectName(), fontBody)));
                
                PdfPCell maxCell = new PdfPCell(new Phrase(detail.getMaxMarks().toString(), fontBody));
                maxCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(maxCell);

                PdfPCell passCell = new PdfPCell(new Phrase(detail.getPassingMarks().toString(), fontBody));
                passCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(passCell);

                PdfPCell obtainedCell = new PdfPCell(new Phrase(detail.getObtainedMarks().toString(), fontBold));
                obtainedCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(obtainedCell);

                PdfPCell gradeCell = new PdfPCell(new Phrase(detail.getGrade(), fontBold));
                gradeCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(gradeCell);

                PdfPCell statusCell = new PdfPCell(new Phrase(detail.getPassStatus(), fontBold));
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                if (detail.getPassStatus().equals("FAIL")) {
                    statusCell.setPhrase(new Phrase(detail.getPassStatus(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.RED)));
                } else {
                    statusCell.setPhrase(new Phrase(detail.getPassStatus(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(0, 153, 76))));
                }
                table.addCell(statusCell);
            }

            document.add(table);

            // Summary Block
            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(50);
            summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            summaryTable.setSpacingAfter(25);

            summaryTable.addCell(new PdfPCell(new Phrase("Total Max Marks:", fontBody)));
            summaryTable.addCell(new PdfPCell(new Phrase(response.getTotalMaxMarks().toString(), fontBold)));
            summaryTable.addCell(new PdfPCell(new Phrase("Total Obtained Marks:", fontBody)));
            summaryTable.addCell(new PdfPCell(new Phrase(response.getTotalObtainedMarks().toString(), fontBold)));
            summaryTable.addCell(new PdfPCell(new Phrase("Final Percentage:", fontBody)));
            summaryTable.addCell(new PdfPCell(new Phrase(response.getPercentage().toString() + "%", fontBold)));
            summaryTable.addCell(new PdfPCell(new Phrase("Final Grade:", fontBody)));
            summaryTable.addCell(new PdfPCell(new Phrase(response.getGrade(), fontBold)));

            document.add(summaryTable);

            // Remarks
            Paragraph teacherRemarks = new Paragraph("Class Teacher Remarks: " + response.getTeacherRemarks(), fontBody);
            teacherRemarks.setSpacingAfter(5);
            document.add(teacherRemarks);

            Paragraph principalRemarks = new Paragraph("Principal Remarks: " + response.getPrincipalRemarks(), fontBody);
            principalRemarks.setSpacingAfter(40);
            document.add(principalRemarks);

            // Signatures block
            PdfPTable signatureTable = new PdfPTable(2);
            signatureTable.setWidthPercentage(100);
            
            PdfPCell cell1 = new PdfPCell(new Phrase("________________________\nClass Teacher Signature", fontBody));
            cell1.setBorder(Rectangle.NO_BORDER);
            cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            PdfPCell cell2 = new PdfPCell(new Phrase("________________________\nPrincipal Signature", fontBody));
            cell2.setBorder(Rectangle.NO_BORDER);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);

            signatureTable.addCell(cell1);
            signatureTable.addCell(cell2);
            document.add(signatureTable);

            document.close();
        } catch (Exception ex) {
            log.error("Error creating report card PDF", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private ReportCardResponse mapToResponse(ReportCard rc) {
        Student student = rc.getStudent();
        Exam exam = rc.getExam();

        // Calculate attendance rate
        AttendancePercentageResponse attendanceStats = attendanceService.getStudentAttendancePercentage(student.getId());

        // Fetch subject mark details
        List<Marks> marksList = marksRepository.findByStudentIdAndExamScheduleExamId(student.getId(), exam.getId());
        List<SubjectMarkDetail> marksDetails = marksList.stream()
                .map(m -> {
                    BigDecimal maxMarks = BigDecimal.valueOf(m.getExamSchedule().getMaxMarks());
                    double percentage = m.getObtainedMarks().divide(maxMarks, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue();
                    String grade = marksService.calculateGrade(percentage);
                    String passStatus = m.getObtainedMarks().compareTo(BigDecimal.valueOf(m.getExamSchedule().getPassingMarks())) >= 0 ? 
                            "PASS" : "FAIL";

                    return SubjectMarkDetail.builder()
                            .subjectId(m.getExamSchedule().getSubject().getId())
                            .subjectName(m.getExamSchedule().getSubject().getName())
                            .maxMarks(m.getExamSchedule().getMaxMarks())
                            .passingMarks(m.getExamSchedule().getPassingMarks())
                            .obtainedMarks(m.getObtainedMarks())
                            .grade(grade)
                            .passStatus(passStatus)
                            .build();
                })
                .collect(Collectors.toList());

        // Calculate Rank in Class
        int rank = 1;
        if (student.getSchoolClass() != null) {
            List<ReportCard> classReportCards = reportCardRepository.findByExamId(exam.getId()).stream()
                    .filter(r -> r.getStudent().getSchoolClass() != null && 
                                 r.getStudent().getSchoolClass().getId().equals(student.getSchoolClass().getId()))
                    .sorted((r1, r2) -> r2.getPercentage().compareTo(r1.getPercentage()))
                    .collect(Collectors.toList());
            for (int i = 0; i < classReportCards.size(); i++) {
                if (classReportCards.get(i).getStudent().getId().equals(student.getId())) {
                    rank = i + 1;
                    break;
                }
            }
        }

        // Calculate CGPA (10.0 scale from percentage)
        double cgpa = rc.getPercentage().divide(BigDecimal.valueOf(10), 2, RoundingMode.HALF_UP).doubleValue();

        return ReportCardResponse.builder()
                .id(rc.getId())
                .studentId(student.getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .admissionNumber(student.getAdmissionNumber())
                .rollNumber(student.getRollNumber())
                .className(student.getSchoolClass() != null ? student.getSchoolClass().getName() : null)
                .sectionName(student.getSection() != null ? student.getSection().getName() : null)
                .examId(exam.getId())
                .examName(exam.getName())
                .totalObtainedMarks(rc.getTotalObtainedMarks())
                .totalMaxMarks(rc.getTotalMaxMarks())
                .percentage(rc.getPercentage())
                .grade(rc.getGrade())
                .passStatus(rc.getStatus())
                .principalRemarks(rc.getPrincipalRemarks())
                .teacherRemarks(rc.getTeacherRemarks())
                .attendancePercentage(attendanceStats.getAttendancePercentage())
                .rank(rank)
                .cgpa(cgpa)
                .marksDetails(marksDetails)
                .build();
    }
}

package com.school.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.school.entity.*;
import com.school.enums.FeeStatus;
import com.school.dto.request.FeeStructureRequest;
import com.school.dto.request.PaymentRequestDto;
import com.school.dto.request.StudentFeeAssignRequest;
import com.school.dto.response.*;
import com.school.exception.BadRequestException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.FeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeeServiceImpl implements FeeService {

    private final FeeStructureRepository feeStructureRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final com.school.service.EmailService emailService;

    @Override
    @Transactional
    public FeeStructureResponse createFeeStructure(FeeStructureRequest request) {
        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));
        }

        FeeStructure feeStructure = FeeStructure.builder()
                .feeName(request.getFeeName())
                .feeCategory(request.getFeeCategory())
                .amount(request.getAmount())
                .dueDate(request.getDueDate())
                .schoolClass(schoolClass)
                .academicYear(request.getAcademicYear())
                .build();

        FeeStructure saved = feeStructureRepository.save(feeStructure);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public FeeStructureResponse updateFeeStructure(Long id, FeeStructureRequest request) {
        FeeStructure feeStructure = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found with id: " + id));

        SchoolClass schoolClass = null;
        if (request.getClassId() != null) {
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));
        }

        feeStructure.setFeeName(request.getFeeName());
        feeStructure.setFeeCategory(request.getFeeCategory());
        feeStructure.setAmount(request.getAmount());
        feeStructure.setDueDate(request.getDueDate());
        feeStructure.setSchoolClass(schoolClass);
        feeStructure.setAcademicYear(request.getAcademicYear());

        FeeStructure updated = feeStructureRepository.save(feeStructure);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteFeeStructure(Long id) {
        if (!feeStructureRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fee structure not found");
        }
        feeStructureRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public FeeStructureResponse getFeeStructureById(Long id) {
        FeeStructure fs = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));
        return mapToResponse(fs);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FeeStructureResponse> getAllFeeStructures(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<FeeStructure> fsPage;

        if (search != null && !search.trim().isEmpty()) {
            fsPage = feeStructureRepository.findByFeeNameContainingIgnoreCase(search, pageable);
        } else {
            fsPage = feeStructureRepository.findAll(pageable);
        }

        List<FeeStructureResponse> responses = fsPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(fsPage, responses);
    }

    @Override
    @Transactional
    public StudentFeeResponse assignFeeToStudent(StudentFeeAssignRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        FeeStructure feeStructure = feeStructureRepository.findById(request.getFeeStructureId())
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        if (studentFeeRepository.existsByStudentIdAndFeeStructureId(student.getId(), feeStructure.getId())) {
            throw new BadRequestException("This fee has already been assigned to this student.");
        }

        BigDecimal discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal lateFee = request.getLateFee() != null ? request.getLateFee() : BigDecimal.ZERO;

        StudentFee studentFee = StudentFee.builder()
                .student(student)
                .feeStructure(feeStructure)
                .totalAmount(feeStructure.getAmount())
                .discountAmount(discount)
                .lateFee(lateFee)
                .paidAmount(BigDecimal.ZERO)
                .build();

        StudentFee saved = studentFeeRepository.save(studentFee);
        String targetEmail = (student.getParent() != null && student.getParent().getEmail() != null) ? 
                student.getParent().getEmail() : student.getEmail();
        emailService.sendFeeAlertEmail(targetEmail, student.getFirstName() + " " + student.getLastName(), 
                feeStructure.getFeeName(), saved.getPendingAmount(), feeStructure.getDueDate());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public List<StudentFeeResponse> bulkAssignClassFee(Long classId, Long feeStructureId) {
        if (!schoolClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found");
        }
        
        FeeStructure feeStructure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        List<Student> classStudents = studentRepository.findAll().stream()
                .filter(s -> s.getSchoolClass() != null && s.getSchoolClass().getId().equals(classId))
                .collect(Collectors.toList());

        List<StudentFeeResponse> results = new ArrayList<>();
        for (Student student : classStudents) {
            if (!studentFeeRepository.existsByStudentIdAndFeeStructureId(student.getId(), feeStructure.getId())) {
                StudentFee studentFee = StudentFee.builder()
                        .student(student)
                        .feeStructure(feeStructure)
                        .totalAmount(feeStructure.getAmount())
                        .discountAmount(BigDecimal.ZERO)
                        .lateFee(BigDecimal.ZERO)
                        .paidAmount(BigDecimal.ZERO)
                        .build();

                StudentFee saved = studentFeeRepository.save(studentFee);
                String targetEmail = (student.getParent() != null && student.getParent().getEmail() != null) ? 
                        student.getParent().getEmail() : student.getEmail();
                emailService.sendFeeAlertEmail(targetEmail, student.getFirstName() + " " + student.getLastName(), 
                        feeStructure.getFeeName(), saved.getPendingAmount(), feeStructure.getDueDate());
                results.add(mapToResponse(saved));
            }
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentFeeResponse> getStudentFees(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }
        return studentFeeRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentFeeResponse getStudentFeeById(Long id) {
        StudentFee sf = studentFeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student fee details not found"));
        return mapToResponse(sf);
    }

    @Override
    @Transactional
    public PaymentResponseDto recordPayment(PaymentRequestDto request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        StudentFee studentFee = studentFeeRepository.findById(request.getStudentFeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Student fee details not found"));

        // Overpayment prevention
        if (request.getAmount().compareTo(studentFee.getPendingAmount()) > 0) {
            throw new BadRequestException("Overpayment block: Payment amount (" + request.getAmount() + ") exceeds outstanding balance (" + studentFee.getPendingAmount() + ").");
        }

        // Generate unique receipt number
        String receiptNumber = "REC-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        while (paymentRepository.existsByReceiptNumber(receiptNumber)) {
            receiptNumber = "REC-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // Check unique transactionId if provided
        if (request.getTransactionId() != null && !request.getTransactionId().trim().isEmpty() &&
                paymentRepository.existsByTransactionId(request.getTransactionId())) {
            throw new BadRequestException("Transaction ID already exists: " + request.getTransactionId());
        }

        Payment payment = Payment.builder()
                .studentFee(studentFee)
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .transactionId(request.getTransactionId())
                .receiptNumber(receiptNumber)
                .remarks(request.getRemarks())
                .createdBy(currentUser)
                .build();

        // Update StudentFee paid amount
        studentFee.setPaidAmount(studentFee.getPaidAmount().add(request.getAmount()));
        studentFeeRepository.save(studentFee); // Triggers recalculation callbacks

        Payment saved = paymentRepository.save(payment);
        Student student = studentFee.getStudent();
        String targetEmail = (student.getParent() != null && student.getParent().getEmail() != null) ? 
                student.getParent().getEmail() : student.getEmail();
        emailService.sendPaymentConfirmationEmail(targetEmail, student.getFirstName() + " " + student.getLastName(), 
                studentFee.getFeeStructure().getFeeName(), request.getAmount(), receiptNumber);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getStudentPayments(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }
        return paymentRepository.findByStudentFeeStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDto getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));
        return mapToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream generateReceiptPdf(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        PaymentResponseDto response = mapToResponse(payment);
        StudentFee sf = payment.getStudentFee();

        Document document = new Document(PageSize.A5);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font fontSubTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.GRAY);
            Font fontBody = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.BLACK);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            // Logo Title
            Paragraph title = new Paragraph("SMART SCHOOL ERP", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(2);
            document.add(title);

            Paragraph receiptLabel = new Paragraph("OFFICIAL PAYMENT RECEIPT", fontSubTitle);
            receiptLabel.setAlignment(Element.ALIGN_CENTER);
            receiptLabel.setSpacingAfter(15);
            document.add(receiptLabel);

            // Receipt Meta
            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            metaTable.setSpacingAfter(15);

            metaTable.addCell(new PdfPCell(new Phrase("Receipt No: " + response.getReceiptNumber(), fontBold)));
            metaTable.addCell(new PdfPCell(new Phrase("Date: " + response.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), fontBody)));
            metaTable.addCell(new PdfPCell(new Phrase("Payment Mode: " + response.getPaymentMode(), fontBody)));
            metaTable.addCell(new PdfPCell(new Phrase("Transaction ID: " + (response.getTransactionId() != null ? response.getTransactionId() : "N/A"), fontBody)));

            for (int i = 0; i < metaTable.getRows().size(); i++) {
                for (PdfPCell cell : metaTable.getRow(i).getCells()) {
                    if (cell != null) cell.setBorder(Rectangle.NO_BORDER);
                }
            }
            document.add(metaTable);

            // Student Info
            PdfPTable studentTable = new PdfPTable(2);
            studentTable.setWidthPercentage(100);
            studentTable.setSpacingAfter(15);

            studentTable.addCell(new PdfPCell(new Phrase("Student Name: " + response.getStudentName(), fontBold)));
            studentTable.addCell(new PdfPCell(new Phrase("Admission Number: " + response.getAdmissionNumber(), fontBody)));
            studentTable.addCell(new PdfPCell(new Phrase("Class: " + response.getClassName(), fontBody)));
            studentTable.addCell(new PdfPCell(new Phrase("Remarks: " + (response.getRemarks() != null ? response.getRemarks() : ""), fontBody)));

            for (int i = 0; i < studentTable.getRows().size(); i++) {
                for (PdfPCell cell : studentTable.getRow(i).getCells()) {
                    if (cell != null) cell.setBorder(Rectangle.NO_BORDER);
                }
            }
            document.add(studentTable);

            // Invoice Grid
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingAfter(15);

            String[] headers = {"Fee Particulars", "Total", "Discount", "Late Fee", "Paid Amount"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, fontHeader));
                cell.setBackgroundColor(new Color(0, 102, 51)); // Green Header
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(4);
                table.addCell(cell);
            }

            table.addCell(new PdfPCell(new Phrase(response.getFeeName(), fontBody)));
            table.addCell(new PdfPCell(new Phrase(sf.getTotalAmount().toString(), fontBody)));
            table.addCell(new PdfPCell(new Phrase(sf.getDiscountAmount().toString(), fontBody)));
            table.addCell(new PdfPCell(new Phrase(sf.getLateFee().toString(), fontBody)));
            table.addCell(new PdfPCell(new Phrase(response.getAmount().toString(), fontBold)));

            document.add(table);

            // Balance Summary
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(50);
            summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
            summary.setSpacingAfter(20);

            summary.addCell(new PdfPCell(new Phrase("Amount Paid Now:", fontBody)));
            summary.addCell(new PdfPCell(new Phrase(response.getAmount().toString(), fontBold)));
            summary.addCell(new PdfPCell(new Phrase("Total Paid Cumulative:", fontBody)));
            summary.addCell(new PdfPCell(new Phrase(sf.getPaidAmount().toString(), fontBody)));
            summary.addCell(new PdfPCell(new Phrase("Outstanding Balance:", fontBody)));
            summary.addCell(new PdfPCell(new Phrase(sf.getPendingAmount().toString(), fontBold)));

            document.add(summary);

            // Footer Stamp
            Paragraph stamp = new Paragraph("Computer Generated Official Receipt - No Signature Required", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7, Color.LIGHT_GRAY));
            stamp.setAlignment(Element.ALIGN_CENTER);
            document.add(stamp);

            document.close();
        } catch (Exception ex) {
            log.error("Error creating receipt PDF", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private FeeStructureResponse mapToResponse(FeeStructure fs) {
        String className = fs.getSchoolClass() != null ? fs.getSchoolClass().getName() : "All Classes";
        return FeeStructureResponse.builder()
                .id(fs.getId())
                .feeName(fs.getFeeName())
                .feeCategory(fs.getFeeCategory())
                .amount(fs.getAmount())
                .dueDate(fs.getDueDate())
                .classId(fs.getSchoolClass() != null ? fs.getSchoolClass().getId() : null)
                .className(className)
                .academicYear(fs.getAcademicYear())
                .build();
    }

    private StudentFeeResponse mapToResponse(StudentFee sf) {
        String studentName = sf.getStudent().getFirstName() + " " + sf.getStudent().getLastName();
        String className = sf.getStudent().getSchoolClass() != null ? sf.getStudent().getSchoolClass().getName() : "N/A";

        return StudentFeeResponse.builder()
                .id(sf.getId())
                .studentId(sf.getStudent().getId())
                .studentName(studentName)
                .admissionNumber(sf.getStudent().getAdmissionNumber())
                .className(className)
                .feeStructureId(sf.getFeeStructure().getId())
                .feeName(sf.getFeeStructure().getFeeName())
                .feeCategory(sf.getFeeStructure().getFeeCategory())
                .totalAmount(sf.getTotalAmount())
                .discountAmount(sf.getDiscountAmount())
                .lateFee(sf.getLateFee())
                .paidAmount(sf.getPaidAmount())
                .pendingAmount(sf.getPendingAmount())
                .dueDate(sf.getFeeStructure().getDueDate())
                .status(sf.getStatus())
                .build();
    }

    private PaymentResponseDto mapToResponse(Payment p) {
        Student student = p.getStudentFee().getStudent();
        String studentName = student.getFirstName() + " " + student.getLastName();
        String className = student.getSchoolClass() != null ? student.getSchoolClass().getName() : "N/A";
        String createdByName = p.getCreatedBy() != null ? p.getCreatedBy().getUsername() : null;

        return PaymentResponseDto.builder()
                .id(p.getId())
                .studentFeeId(p.getStudentFee().getId())
                .studentName(studentName)
                .admissionNumber(student.getAdmissionNumber())
                .className(className)
                .feeName(p.getStudentFee().getFeeStructure().getFeeName())
                .paymentDate(p.getPaymentDate())
                .amount(p.getAmount())
                .paymentMode(p.getPaymentMode())
                .transactionId(p.getTransactionId())
                .receiptNumber(p.getReceiptNumber())
                .remarks(p.getRemarks())
                .createdByName(createdByName)
                .build();
    }
}

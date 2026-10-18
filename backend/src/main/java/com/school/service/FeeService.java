package com.school.service;

import com.school.dto.request.FeeStructureRequest;
import com.school.dto.request.PaymentRequestDto;
import com.school.dto.request.StudentFeeAssignRequest;
import com.school.dto.response.*;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface FeeService {
    // Fee Structure
    FeeStructureResponse createFeeStructure(FeeStructureRequest request);
    FeeStructureResponse updateFeeStructure(Long id, FeeStructureRequest request);
    void deleteFeeStructure(Long id);
    FeeStructureResponse getFeeStructureById(Long id);
    PageResponse<FeeStructureResponse> getAllFeeStructures(int page, int size, String sortBy, String sortDir, String search);

    // Student Fees Assignment
    StudentFeeResponse assignFeeToStudent(StudentFeeAssignRequest request);
    List<StudentFeeResponse> bulkAssignClassFee(Long classId, Long feeStructureId);
    List<StudentFeeResponse> getStudentFees(Long studentId);
    StudentFeeResponse getStudentFeeById(Long id);

    // Payments
    PaymentResponseDto recordPayment(PaymentRequestDto request, String currentUsername);
    List<PaymentResponseDto> getStudentPayments(Long studentId);
    PaymentResponseDto getPaymentById(Long id);
    ByteArrayInputStream generateReceiptPdf(Long paymentId);
}

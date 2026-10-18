package com.school.service;

import com.school.dto.request.ReportCardRequest;
import com.school.dto.response.ReportCardResponse;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface ReportCardService {
    ReportCardResponse generateReportCard(ReportCardRequest request);
    ReportCardResponse getReportCardById(Long id);
    ReportCardResponse getReportCardByStudentAndExam(Long studentId, Long examId);
    List<ReportCardResponse> getReportCardsByStudentId(Long studentId);
    
    // PDF Generation
    ByteArrayInputStream generateReportCardPdf(Long id);
}

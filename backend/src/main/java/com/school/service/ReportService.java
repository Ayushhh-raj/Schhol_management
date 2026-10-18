package com.school.service;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;

public interface ReportService {
    ByteArrayInputStream exportAttendanceExcel(Long classId, Long sectionId, LocalDate startDate, LocalDate endDate);
    ByteArrayInputStream exportAttendancePdf(Long classId, Long sectionId, LocalDate startDate, LocalDate endDate);
    
    ByteArrayInputStream exportMarksExcel(Long examId, Long classId);
    ByteArrayInputStream exportMarksPdf(Long examId, Long classId);
    
    ByteArrayInputStream exportFeeCollectionExcel(LocalDate startDate, LocalDate endDate);
    ByteArrayInputStream exportFeeCollectionPdf(LocalDate startDate, LocalDate endDate);
}

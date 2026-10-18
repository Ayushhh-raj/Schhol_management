package com.school.service;

import com.school.dto.request.BulkMarksRequest;
import com.school.dto.request.MarksRequest;
import com.school.dto.response.MarksResponse;

import java.util.List;

public interface MarksService {
    MarksResponse enterMarks(MarksRequest request, String currentUsername);
    List<MarksResponse> enterBulkMarks(BulkMarksRequest request, String currentUsername);
    MarksResponse updateMarks(Long id, MarksRequest request, String currentUsername);
    void deleteMarks(Long id);
    MarksResponse getMarksById(Long id);
    List<MarksResponse> getMarksByStudentAndExam(Long studentId, Long examId);
    List<MarksResponse> getMarksByScheduleId(Long examScheduleId);
    List<MarksResponse> getClassExamMarks(Long examId, Long classId);
    
    String calculateGrade(double percentage);
}

package com.school.service;

import com.school.dto.request.ExamRequest;
import com.school.dto.request.ExamScheduleRequest;
import com.school.dto.response.ExamResponse;
import com.school.dto.response.ExamScheduleResponse;
import com.school.dto.response.PageResponse;

import java.util.List;

public interface ExamService {
    ExamResponse createExam(ExamRequest request);
    ExamResponse updateExam(Long id, ExamRequest request);
    void deleteExam(Long id);
    ExamResponse getExamById(Long id);
    PageResponse<ExamResponse> getAllExams(int page, int size, String sortBy, String sortDir, String search);
    
    // Schedules
    ExamScheduleResponse createSchedule(ExamScheduleRequest request);
    ExamScheduleResponse updateSchedule(Long id, ExamScheduleRequest request);
    void deleteSchedule(Long id);
    List<ExamScheduleResponse> getSchedulesByExamId(Long examId);
    List<ExamScheduleResponse> getSchedulesByExamIdAndClassId(Long examId, Long classId);
    ExamScheduleResponse getScheduleById(Long id);
}

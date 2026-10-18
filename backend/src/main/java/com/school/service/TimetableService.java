package com.school.service;

import com.school.dto.request.TimetableRequest;
import com.school.dto.response.TimetableResponse;

import java.util.List;

public interface TimetableService {
    TimetableResponse createTimetable(TimetableRequest request);
    TimetableResponse updateTimetable(Long id, TimetableRequest request);
    void deleteTimetable(Long id);
    TimetableResponse getTimetableById(Long id);
    List<TimetableResponse> getTimetableByClassAndSection(Long classId, Long sectionId);
    List<TimetableResponse> getTimetableByTeacher(Long teacherId);
    List<TimetableResponse> getAllTimetable();
}

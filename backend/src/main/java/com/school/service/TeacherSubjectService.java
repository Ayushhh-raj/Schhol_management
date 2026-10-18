package com.school.service;

import com.school.dto.request.TeacherSubjectRequest;
import com.school.dto.response.TeacherSubjectResponse;

import java.util.List;

public interface TeacherSubjectService {
    TeacherSubjectResponse assignTeacherSubject(TeacherSubjectRequest request);
    void removeTeacherSubject(Long id);
    List<TeacherSubjectResponse> getTeacherSubjects(Long teacherId);
    List<TeacherSubjectResponse> getSectionTeacherSubjects(Long classId, Long sectionId);
    TeacherSubjectResponse getTeacherSubjectById(Long id);
    List<TeacherSubjectResponse> getAllAssignments();
}

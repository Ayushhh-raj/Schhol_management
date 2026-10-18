package com.school.service;

import com.school.dto.request.ClassRequest;
import com.school.dto.response.ClassResponse;
import com.school.dto.response.PageResponse;
import com.school.dto.response.SubjectResponse;

import java.util.List;

public interface SchoolClassService {
    ClassResponse createClass(ClassRequest request);
    ClassResponse updateClass(Long id, ClassRequest request);
    void deleteClass(Long id);
    ClassResponse getClassById(Long id);
    PageResponse<ClassResponse> getAllClasses(int page, int size, String sortBy, String sortDir, String search);
    ClassResponse assignSubjectsToClass(Long classId, List<Long> subjectIds);
    List<SubjectResponse> getClassSubjects(Long classId);
}

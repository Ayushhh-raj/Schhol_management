package com.school.service;

import com.school.dto.request.SubjectRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.SubjectResponse;

import java.util.List;

public interface SubjectService {
    SubjectResponse createSubject(SubjectRequest request);
    SubjectResponse updateSubject(Long id, SubjectRequest request);
    void deleteSubject(Long id);
    SubjectResponse getSubjectById(Long id);
    PageResponse<SubjectResponse> getAllSubjects(int page, int size, String sortBy, String sortDir, String search);
    List<SubjectResponse> getSubjectsByClassId(Long classId);
}

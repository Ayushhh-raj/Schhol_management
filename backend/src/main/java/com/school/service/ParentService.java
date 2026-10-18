package com.school.service;

import com.school.dto.request.ParentRequest;
import com.school.dto.response.ParentResponse;
import com.school.dto.response.PageResponse;
import com.school.dto.response.StudentResponse;

import java.util.List;

public interface ParentService {
    ParentResponse createParent(ParentRequest request);
    ParentResponse updateParent(Long id, ParentRequest request);
    void deleteParent(Long id);
    ParentResponse getParentById(Long id);
    PageResponse<ParentResponse> getAllParents(int page, int size, String sortBy, String sortDir, String search);
    ParentResponse linkStudentToParent(Long parentId, Long studentId);
    ParentResponse unlinkStudent(Long parentId, Long studentId);
    ParentResponse getParentByUserId(Long userId);
    List<StudentResponse> getChildrenOfParent(Long parentId);
    
    // Security check helper
    void validateParentAccessToStudent(Long parentUserId, Long studentId);
}

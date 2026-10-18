package com.school.service;

import com.school.dto.request.AssignmentRequest;
import com.school.dto.response.AssignmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssignmentService {
    AssignmentResponse createAssignment(AssignmentRequest request, MultipartFile file);
    AssignmentResponse updateAssignment(Long id, AssignmentRequest request, MultipartFile file);
    void deleteAssignment(Long id);
    AssignmentResponse getAssignmentById(Long id);
    List<AssignmentResponse> getAssignmentsByClassAndSection(Long classId, Long sectionId);
    List<AssignmentResponse> getAssignmentsByTeacher(Long teacherId);
    List<AssignmentResponse> getAllAssignments();
    
    // Security check
    void validateTeacherAccess(Long assignmentId, String currentUsername);
}

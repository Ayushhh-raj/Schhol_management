package com.school.service;

import com.school.dto.request.StudentRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.StudentResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StudentService {
    StudentResponse createStudent(StudentRequest request);
    StudentResponse updateStudent(Long id, StudentRequest request);
    void deleteStudent(Long id);
    StudentResponse getStudentById(Long id);
    PageResponse<StudentResponse> getAllStudents(int page, int size, String sortBy, String sortDir, 
                                                 Long classId, Long sectionId, String gender, String status, String search);
    StudentResponse uploadPhoto(Long id, MultipartFile file);
    StudentResponse updateStatus(Long id, String status);
    StudentResponse getStudentByUserId(Long userId);
}

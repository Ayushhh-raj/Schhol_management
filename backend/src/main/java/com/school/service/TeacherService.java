package com.school.service;

import com.school.dto.request.TeacherRequest;
import com.school.dto.response.PageResponse;
import com.school.dto.response.TeacherResponse;
import org.springframework.web.multipart.MultipartFile;

public interface TeacherService {
    TeacherResponse createTeacher(TeacherRequest request);
    TeacherResponse updateTeacher(Long id, TeacherRequest request);
    void deleteTeacher(Long id);
    TeacherResponse getTeacherById(Long id);
    PageResponse<TeacherResponse> getAllTeachers(int page, int size, String sortBy, String sortDir, String status, String search);
    TeacherResponse uploadPhoto(Long id, MultipartFile file);
    TeacherResponse updateStatus(Long id, String status);
    TeacherResponse getTeacherByUserId(Long userId);
}

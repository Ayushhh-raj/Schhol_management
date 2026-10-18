package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.RoleType;
import com.school.dto.request.AssignmentRequest;
import com.school.dto.response.AssignmentResponse;
import com.school.exception.BadRequestException;
import com.school.exception.ForbiddenException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.AssignmentService;
import com.school.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public AssignmentResponse createAssignment(AssignmentRequest request, MultipartFile file) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!section.getSchoolClass().getId().equals(schoolClass.getId())) {
            throw new BadRequestException("Section must belong to the selected class.");
        }

        if (request.getSubmissionDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Submission date cannot be in the past.");
        }

        String storedFileName = null;
        Long fileSize = null;
        if (file != null && !file.isEmpty()) {
            fileStorageService.validateDocument(file);
            storedFileName = fileStorageService.storeFile(file);
            fileSize = file.getSize();
        }

        Assignment assignment = Assignment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .schoolClass(schoolClass)
                .section(section)
                .subject(subject)
                .teacher(teacher)
                .submissionDate(request.getSubmissionDate())
                .filePath(storedFileName)
                .fileName(file != null ? file.getOriginalFilename() : null)
                .fileSize(fileSize)
                .build();

        Assignment saved = assignmentRepository.save(assignment);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public AssignmentResponse updateAssignment(Long id, AssignmentRequest request, MultipartFile file) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!section.getSchoolClass().getId().equals(schoolClass.getId())) {
            throw new BadRequestException("Section must belong to the selected class.");
        }

        if (request.getSubmissionDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Submission date cannot be in the past.");
        }

        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setSchoolClass(schoolClass);
        assignment.setSection(section);
        assignment.setSubject(subject);
        assignment.setTeacher(teacher);
        assignment.setSubmissionDate(request.getSubmissionDate());

        if (file != null && !file.isEmpty()) {
            fileStorageService.validateDocument(file);
            if (assignment.getFilePath() != null) {
                fileStorageService.deleteFile(assignment.getFilePath());
            }
            String storedFileName = fileStorageService.storeFile(file);
            assignment.setFilePath(storedFileName);
            assignment.setFileName(file.getOriginalFilename());
            assignment.setFileSize(file.getSize());
        }

        Assignment updated = assignmentRepository.save(assignment);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (assignment.getFilePath() != null) {
            fileStorageService.deleteFile(assignment.getFilePath());
        }

        assignmentRepository.delete(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        return mapToResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsByClassAndSection(Long classId, Long sectionId) {
        return assignmentRepository.findBySchoolClassIdAndSectionId(classId, sectionId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsByTeacher(Long teacherId) {
        return assignmentRepository.findByTeacherId(teacherId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAllAssignments() {
        return assignmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public void validateTeacherAccess(Long assignmentId, String currentUsername) {
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            Teacher teacher = teacherRepository.findByUserUsername(currentUsername)
                    .orElseThrow(() -> new ForbiddenException("Teacher profile not found"));

            Assignment assignment = assignmentRepository.findById(assignmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

            if (!assignment.getTeacher().getId().equals(teacher.getId())) {
                throw new ForbiddenException("Access Denied: You can only manage your own assignments.");
            }
        }
    }

    private AssignmentResponse mapToResponse(Assignment a) {
        String teacherName = a.getTeacher().getFirstName() + " " + a.getTeacher().getLastName();
        String downloadUrl = a.getFilePath() != null ? "/uploads/" + a.getFilePath() : null;

        return AssignmentResponse.builder()
                .id(a.getId())
                .title(a.getTitle())
                .description(a.getDescription())
                .classId(a.getSchoolClass().getId())
                .className(a.getSchoolClass().getName())
                .sectionId(a.getSection().getId())
                .sectionName(a.getSection().getName())
                .subjectId(a.getSubject().getId())
                .subjectName(a.getSubject().getName())
                .teacherId(a.getTeacher().getId())
                .teacherName(teacherName)
                .assignmentDate(a.getAssignmentDate())
                .submissionDate(a.getSubmissionDate())
                .fileName(a.getFileName())
                .fileSize(a.getFileSize())
                .downloadUrl(downloadUrl)
                .build();
    }
}

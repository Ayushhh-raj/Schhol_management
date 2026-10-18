package com.school.service.impl;

import com.school.entity.SchoolClass;
import com.school.entity.Subject;
import com.school.entity.Teacher;
import com.school.dto.request.ClassRequest;
import com.school.dto.response.ClassResponse;
import com.school.dto.response.PageResponse;
import com.school.dto.response.SubjectResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.SchoolClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchoolClassServiceImpl implements SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final SectionRepository sectionRepository;

    @Override
    @Transactional
    public ClassResponse createClass(ClassRequest request) {
        if (schoolClassRepository.existsByCodeAndAcademicYear(request.getCode(), request.getAcademicYear())) {
            throw new DuplicateResourceException("Class with code " + request.getCode() + " already exists for academic year " + request.getAcademicYear());
        }

        Teacher teacher = null;
        if (request.getClassTeacherId() != null) {
            teacher = teacherRepository.findById(request.getClassTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getClassTeacherId()));
        }

        SchoolClass schoolClass = SchoolClass.builder()
                .name(request.getName())
                .code(request.getCode())
                .academicYear(request.getAcademicYear())
                .classTeacher(teacher)
                .build();

        SchoolClass savedClass = schoolClassRepository.save(schoolClass);
        return mapToResponse(savedClass);
    }

    @Override
    @Transactional
    public ClassResponse updateClass(Long id, ClassRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));

        // Check uniqueness if code or year changes
        if ((!schoolClass.getCode().equalsIgnoreCase(request.getCode()) || 
             !schoolClass.getAcademicYear().equalsIgnoreCase(request.getAcademicYear())) &&
                schoolClassRepository.existsByCodeAndAcademicYear(request.getCode(), request.getAcademicYear())) {
            throw new DuplicateResourceException("Class with code " + request.getCode() + " already exists for academic year " + request.getAcademicYear());
        }

        Teacher teacher = null;
        if (request.getClassTeacherId() != null) {
            teacher = teacherRepository.findById(request.getClassTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getClassTeacherId()));
        }

        schoolClass.setName(request.getName());
        schoolClass.setCode(request.getCode());
        schoolClass.setAcademicYear(request.getAcademicYear());
        schoolClass.setClassTeacher(teacher);

        SchoolClass updatedClass = schoolClassRepository.save(schoolClass);
        return mapToResponse(updatedClass);
    }

    @Override
    @Transactional
    public void deleteClass(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));

        // Validation against dependent data
        if (studentRepository.countBySchoolClassId(id) > 0) {
            throw new BadRequestException("Cannot delete class: Students are assigned to this class.");
        }
        if (!sectionRepository.findBySchoolClassId(id).isEmpty()) {
            throw new BadRequestException("Cannot delete class: Active sections exist in this class.");
        }

        schoolClassRepository.delete(schoolClass);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassResponse getClassById(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));
        return mapToResponse(schoolClass);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ClassResponse> getAllClasses(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<SchoolClass> classPage;

        if (search != null && !search.trim().isEmpty()) {
            classPage = schoolClassRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(search, search, pageable);
        } else {
            classPage = schoolClassRepository.findAll(pageable);
        }

        List<ClassResponse> responses = classPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(classPage, responses);
    }

    @Override
    @Transactional
    public ClassResponse assignSubjectsToClass(Long classId, List<Long> subjectIds) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + classId));

        List<Subject> subjects = subjectRepository.findAllById(subjectIds);
        schoolClass.setSubjects(new HashSet<>(subjects));

        SchoolClass savedClass = schoolClassRepository.save(schoolClass);
        return mapToResponse(savedClass);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectResponse> getClassSubjects(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + classId));

        return schoolClass.getSubjects().stream()
                .map(subject -> SubjectResponse.builder()
                        .id(subject.getId())
                        .name(subject.getName())
                        .code(subject.getCode())
                        .description(subject.getDescription())
                        .build())
                .collect(Collectors.toList());
    }

    private ClassResponse mapToResponse(SchoolClass schoolClass) {
        String teacherName = schoolClass.getClassTeacher() != null ? 
                schoolClass.getClassTeacher().getFirstName() + " " + schoolClass.getClassTeacher().getLastName() : null;
        
        List<SubjectResponse> subjects = schoolClass.getSubjects() == null ? List.of() :
                schoolClass.getSubjects().stream()
                        .map(sub -> SubjectResponse.builder()
                                .id(sub.getId())
                                .name(sub.getName())
                                .code(sub.getCode())
                                .description(sub.getDescription())
                                .build())
                        .collect(Collectors.toList());

        return ClassResponse.builder()
                .id(schoolClass.getId())
                .name(schoolClass.getName())
                .code(schoolClass.getCode())
                .academicYear(schoolClass.getAcademicYear())
                .classTeacherId(schoolClass.getClassTeacher() != null ? schoolClass.getClassTeacher().getId() : null)
                .classTeacherName(teacherName)
                .subjects(subjects)
                .build();
    }
}

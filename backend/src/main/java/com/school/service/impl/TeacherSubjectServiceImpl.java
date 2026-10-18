package com.school.service.impl;

import com.school.entity.*;
import com.school.dto.request.TeacherSubjectRequest;
import com.school.dto.response.TeacherSubjectResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.TeacherSubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherSubjectServiceImpl implements TeacherSubjectService {

    private final TeacherSubjectRepository teacherSubjectRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;

    @Override
    @Transactional
    public TeacherSubjectResponse assignTeacherSubject(TeacherSubjectRequest request) {
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getTeacherId()));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + request.getSectionId()));

        // Validation: Section must belong to the selected class
        if (!section.getSchoolClass().getId().equals(schoolClass.getId())) {
            throw new BadRequestException("The section must belong to the assigned class.");
        }

        // Validation: Subject must be assigned to the class
        if (!schoolClass.getSubjects().contains(subject)) {
            throw new BadRequestException("The subject must be assigned to the class before assigning to a teacher.");
        }

        // Validation: Prevent duplicate mapping
        if (teacherSubjectRepository.existsByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(
                request.getTeacherId(), request.getSubjectId(), request.getClassId(), request.getSectionId())) {
            throw new DuplicateResourceException("This teacher-subject assignment already exists for this class and section.");
        }

        TeacherSubject assignment = TeacherSubject.builder()
                .teacher(teacher)
                .subject(subject)
                .schoolClass(schoolClass)
                .section(section)
                .build();

        TeacherSubject saved = teacherSubjectRepository.save(assignment);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void removeTeacherSubject(Long id) {
        if (!teacherSubjectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found with id: " + id);
        }
        teacherSubjectRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherSubjectResponse> getTeacherSubjects(Long teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found with id: " + teacherId);
        }
        return teacherSubjectRepository.findByTeacherId(teacherId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherSubjectResponse> getSectionTeacherSubjects(Long classId, Long sectionId) {
        return teacherSubjectRepository.findBySchoolClassIdAndSectionId(classId, sectionId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherSubjectResponse getTeacherSubjectById(Long id) {
        TeacherSubject ts = teacherSubjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));
        return mapToResponse(ts);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherSubjectResponse> getAllAssignments() {
        return teacherSubjectRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TeacherSubjectResponse mapToResponse(TeacherSubject ts) {
        return TeacherSubjectResponse.builder()
                .id(ts.getId())
                .teacherId(ts.getTeacher().getId())
                .teacherName(ts.getTeacher().getFirstName() + " " + ts.getTeacher().getLastName())
                .subjectId(ts.getSubject().getId())
                .subjectName(ts.getSubject().getName())
                .classId(ts.getSchoolClass().getId())
                .className(ts.getSchoolClass().getName())
                .sectionId(ts.getSection().getId())
                .sectionName(ts.getSection().getName())
                .build();
    }
}

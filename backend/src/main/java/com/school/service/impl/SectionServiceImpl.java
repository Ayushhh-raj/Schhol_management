package com.school.service.impl;

import com.school.entity.SchoolClass;
import com.school.entity.Section;
import com.school.entity.Teacher;
import com.school.dto.request.SectionRequest;
import com.school.dto.response.SectionResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.SchoolClassRepository;
import com.school.repository.SectionRepository;
import com.school.repository.StudentRepository;
import com.school.repository.TeacherRepository;
import com.school.service.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

    private final SectionRepository sectionRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public SectionResponse createSection(SectionRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));

        if (sectionRepository.existsBySchoolClassIdAndCode(request.getClassId(), request.getCode())) {
            throw new DuplicateResourceException("Section with code " + request.getCode() + " already exists in class " + schoolClass.getName());
        }

        Teacher teacher = null;
        if (request.getSectionTeacherId() != null) {
            teacher = teacherRepository.findById(request.getSectionTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getSectionTeacherId()));
        }

        Section section = Section.builder()
                .name(request.getName())
                .code(request.getCode())
                .schoolClass(schoolClass)
                .sectionTeacher(teacher)
                .build();

        Section savedSection = sectionRepository.save(section);
        return mapToResponse(savedSection);
    }

    @Override
    @Transactional
    public SectionResponse updateSection(Long id, SectionRequest request) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + id));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));

        // Check if code changes and code already exists in the same class
        if ((!section.getCode().equalsIgnoreCase(request.getCode()) || 
             !section.getSchoolClass().getId().equals(request.getClassId())) &&
                sectionRepository.existsBySchoolClassIdAndCode(request.getClassId(), request.getCode())) {
            throw new DuplicateResourceException("Section with code " + request.getCode() + " already exists in class " + schoolClass.getName());
        }

        Teacher teacher = null;
        if (request.getSectionTeacherId() != null) {
            teacher = teacherRepository.findById(request.getSectionTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getSectionTeacherId()));
        }

        section.setName(request.getName());
        section.setCode(request.getCode());
        section.setSchoolClass(schoolClass);
        section.setSectionTeacher(teacher);

        Section updatedSection = sectionRepository.save(section);
        return mapToResponse(updatedSection);
    }

    @Override
    @Transactional
    public void deleteSection(Long id) {
        if (!sectionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Section not found with id: " + id);
        }

        // Dependent students validation
        if (studentRepository.countBySectionId(id) > 0) {
            throw new BadRequestException("Cannot delete section: Students are assigned to this section.");
        }

        sectionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SectionResponse getSectionById(Long id) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + id));
        return mapToResponse(section);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionResponse> getSectionsByClassId(Long classId) {
        if (!schoolClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found with id: " + classId);
        }
        return sectionRepository.findBySchoolClassId(classId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionResponse> getAllSections() {
        return sectionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private SectionResponse mapToResponse(Section section) {
        String teacherName = section.getSectionTeacher() != null ? 
                section.getSectionTeacher().getFirstName() + " " + section.getSectionTeacher().getLastName() : null;

        return SectionResponse.builder()
                .id(section.getId())
                .name(section.getName())
                .code(section.getCode())
                .classId(section.getSchoolClass().getId())
                .className(section.getSchoolClass().getName())
                .sectionTeacherId(section.getSectionTeacher() != null ? section.getSectionTeacher().getId() : null)
                .sectionTeacherName(teacherName)
                .build();
    }
}

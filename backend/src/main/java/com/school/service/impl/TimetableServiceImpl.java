package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.SchoolDay;
import com.school.dto.request.TimetableRequest;
import com.school.dto.response.TimetableResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private final TimetableRepository timetableRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;

    @Override
    @Transactional
    public TimetableResponse createTimetable(TimetableRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        validateTimetableSlot(request, schoolClass, section, subject, teacher, null);

        Timetable timetable = Timetable.builder()
                .schoolClass(schoolClass)
                .section(section)
                .subject(subject)
                .teacher(teacher)
                .dayOfWeek(request.getDayOfWeek())
                .periodNumber(request.getPeriodNumber())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        Timetable saved = timetableRepository.save(timetable);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TimetableResponse updateTimetable(Long id, TimetableRequest request) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable record not found"));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        validateTimetableSlot(request, schoolClass, section, subject, teacher, id);

        timetable.setSchoolClass(schoolClass);
        timetable.setSection(section);
        timetable.setSubject(subject);
        timetable.setTeacher(teacher);
        timetable.setDayOfWeek(request.getDayOfWeek());
        timetable.setPeriodNumber(request.getPeriodNumber());
        timetable.setStartTime(request.getStartTime());
        timetable.setEndTime(request.getEndTime());

        Timetable updated = timetableRepository.save(timetable);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteTimetable(Long id) {
        if (!timetableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Timetable record not found");
        }
        timetableRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public TimetableResponse getTimetableById(Long id) {
        Timetable t = timetableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable record not found"));
        return mapToResponse(t);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getTimetableByClassAndSection(Long classId, Long sectionId) {
        return timetableRepository.findBySchoolClassIdAndSectionId(classId, sectionId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getTimetableByTeacher(Long teacherId) {
        return timetableRepository.findByTeacherId(teacherId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getAllTimetable() {
        return timetableRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void validateTimetableSlot(TimetableRequest request, SchoolClass schoolClass, Section section, 
                                        Subject subject, Teacher teacher, Long id) {
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BadRequestException("Start time must be before end time.");
        }

        if (!section.getSchoolClass().getId().equals(schoolClass.getId())) {
            throw new BadRequestException("The section must belong to the selected class.");
        }

        boolean isTeacherAssigned = teacherSubjectRepository.existsByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(
                teacher.getId(), subject.getId(), schoolClass.getId(), section.getId());
        if (!isTeacherAssigned) {
            throw new BadRequestException("Teacher must be assigned to teach this subject in this class & section before scheduling.");
        }

        boolean classPeriodExists = (id == null) ?
                timetableRepository.existsBySchoolClassIdAndSectionIdAndDayOfWeekAndPeriodNumber(
                        schoolClass.getId(), section.getId(), request.getDayOfWeek(), request.getPeriodNumber()) :
                timetableRepository.existsBySchoolClassIdAndSectionIdAndDayOfWeekAndPeriodNumberAndIdNot(
                        schoolClass.getId(), section.getId(), request.getDayOfWeek(), request.getPeriodNumber(), id);
        if (classPeriodExists) {
            throw new DuplicateResourceException("Class Period conflict: This class and section already has a subject scheduled for Period " + request.getPeriodNumber() + " on " + request.getDayOfWeek());
        }

        if (timetableRepository.existsClassTimeOverlap(schoolClass.getId(), section.getId(), request.getDayOfWeek(), request.getStartTime(), request.getEndTime(), id)) {
            throw new DuplicateResourceException("Class Time Overlap: This class and section has an overlapping period scheduled.");
        }

        boolean teacherPeriodExists = (id == null) ?
                timetableRepository.existsByTeacherIdAndDayOfWeekAndPeriodNumber(teacher.getId(), request.getDayOfWeek(), request.getPeriodNumber()) :
                timetableRepository.existsByTeacherIdAndDayOfWeekAndPeriodNumberAndIdNot(teacher.getId(), request.getDayOfWeek(), request.getPeriodNumber(), id);
        if (teacherPeriodExists) {
            throw new DuplicateResourceException("Teacher Period conflict: This teacher is already scheduled to teach another class during Period " + request.getPeriodNumber() + " on " + request.getDayOfWeek());
        }

        if (timetableRepository.existsTeacherTimeOverlap(teacher.getId(), request.getDayOfWeek(), request.getStartTime(), request.getEndTime(), id)) {
            throw new DuplicateResourceException("Teacher Time Overlap: This teacher has an overlapping class scheduled.");
        }
    }

    private TimetableResponse mapToResponse(Timetable t) {
        String teacherName = t.getTeacher().getFirstName() + " " + t.getTeacher().getLastName();
        return TimetableResponse.builder()
                .id(t.getId())
                .classId(t.getSchoolClass().getId())
                .className(t.getSchoolClass().getName())
                .sectionId(t.getSection().getId())
                .sectionName(t.getSection().getName())
                .subjectId(t.getSubject().getId())
                .subjectName(t.getSubject().getName())
                .teacherId(t.getTeacher().getId())
                .teacherName(teacherName)
                .dayOfWeek(t.getDayOfWeek())
                .periodNumber(t.getPeriodNumber())
                .startTime(t.getStartTime())
                .endTime(t.getEndTime())
                .build();
    }
}

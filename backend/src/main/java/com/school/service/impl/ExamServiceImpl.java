package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.ExamStatus;
import com.school.dto.request.ExamRequest;
import com.school.dto.request.ExamScheduleRequest;
import com.school.dto.response.ExamResponse;
import com.school.dto.response.ExamScheduleResponse;
import com.school.dto.response.PageResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final com.school.service.EmailService emailService;

    @Override
    @Transactional
    public ExamResponse createExam(ExamRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Start date cannot be after end date.");
        }

        Exam exam = Exam.builder()
                .name(request.getName())
                .type(request.getType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .academicYear(request.getAcademicYear())
                .status(request.getStatus() != null ? request.getStatus() : ExamStatus.SCHEDULED)
                .build();

        Exam saved = examRepository.save(exam);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public ExamResponse updateExam(Long id, ExamRequest request) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Start date cannot be after end date.");
        }

        exam.setName(request.getName());
        exam.setType(request.getType());
        exam.setStartDate(request.getStartDate());
        exam.setEndDate(request.getEndDate());
        exam.setAcademicYear(request.getAcademicYear());
        if (request.getStatus() != null) {
            exam.setStatus(request.getStatus());
        }

        Exam updated = examRepository.save(exam);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        if (!examRepository.existsById(id)) {
            throw new ResourceNotFoundException("Exam not found with id: " + id);
        }
        examRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));
        return mapToResponse(exam);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ExamResponse> getAllExams(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Exam> examPage;

        if (search != null && !search.trim().isEmpty()) {
            examPage = examRepository.findByNameContainingIgnoreCase(search, pageable);
        } else {
            examPage = examRepository.findAll(pageable);
        }

        List<ExamResponse> responses = examPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.from(examPage, responses);
    }

    @Override
    @Transactional
    public ExamScheduleResponse createSchedule(ExamScheduleRequest request) {
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + request.getExamId()));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));

        // Verification Rules
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BadRequestException("Start time must be before end time.");
        }

        if (request.getPassingMarks() > request.getMaxMarks()) {
            throw new BadRequestException("Passing marks cannot exceed maximum marks.");
        }

        // Check if subject is mapped to this class
        if (!schoolClass.getSubjects().contains(subject)) {
            throw new BadRequestException("Subject must be assigned to the class before scheduling an exam.");
        }

        // Check duplicate schedule for same subject in same exam class
        if (examScheduleRepository.existsByExamIdAndSchoolClassIdAndSubjectId(request.getExamId(), request.getClassId(), request.getSubjectId())) {
            throw new DuplicateResourceException("An exam schedule for this subject and class already exists in this exam.");
        }

        // Conflict Checks
        if (examScheduleRepository.existsClassConflict(request.getClassId(), request.getExamDate(), request.getStartTime(), request.getEndTime(), null)) {
            throw new DuplicateResourceException("Class conflict: This class already has an exam scheduled during this time slot.");
        }

        if (request.getRoomNumber() != null && !request.getRoomNumber().trim().isEmpty() &&
                examScheduleRepository.existsRoomConflict(request.getRoomNumber(), request.getExamDate(), request.getStartTime(), request.getEndTime(), null)) {
            throw new DuplicateResourceException("Room conflict: The room is already occupied during this time slot.");
        }

        ExamSchedule schedule = ExamSchedule.builder()
                .exam(exam)
                .schoolClass(schoolClass)
                .subject(subject)
                .examDate(request.getExamDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .maxMarks(request.getMaxMarks())
                .passingMarks(request.getPassingMarks())
                .roomNumber(request.getRoomNumber())
                .build();

        ExamSchedule saved = examScheduleRepository.save(schedule);
        
        try {
            List<Student> classStudents = studentRepository.findAll().stream()
                    .filter(s -> s.getSchoolClass() != null && s.getSchoolClass().getId().equals(schoolClass.getId()))
                    .collect(Collectors.toList());
            for (Student student : classStudents) {
                String targetEmail = (student.getParent() != null && student.getParent().getEmail() != null) ? 
                        student.getParent().getEmail() : student.getEmail();
                emailService.sendExamScheduledEmail(targetEmail, student.getFirstName() + " " + student.getLastName(), 
                        exam.getName(), subject.getName(), saved.getExamDate(), saved.getStartTime());
            }
        } catch (Exception ex) {
            log.error("Failed to trigger exam schedule notification emails", ex);
        }

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public ExamScheduleResponse updateSchedule(Long id, ExamScheduleRequest request) {
        ExamSchedule schedule = examScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule not found with id: " + id));

        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + request.getExamId()));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));

        // Verification Rules
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BadRequestException("Start time must be before end time.");
        }

        if (request.getPassingMarks() > request.getMaxMarks()) {
            throw new BadRequestException("Passing marks cannot exceed maximum marks.");
        }

        // Check if subject is mapped to this class
        if (!schoolClass.getSubjects().contains(subject)) {
            throw new BadRequestException("Subject must be assigned to the class before scheduling an exam.");
        }

        if (examScheduleRepository.existsByExamIdAndSchoolClassIdAndSubjectIdAndIdNot(request.getExamId(), request.getClassId(), request.getSubjectId(), id)) {
            throw new DuplicateResourceException("An exam schedule for this subject and class already exists in this exam.");
        }

        // Conflict Checks
        if (examScheduleRepository.existsClassConflict(request.getClassId(), request.getExamDate(), request.getStartTime(), request.getEndTime(), id)) {
            throw new DuplicateResourceException("Class conflict: This class already has an exam scheduled during this time slot.");
        }

        if (request.getRoomNumber() != null && !request.getRoomNumber().trim().isEmpty() &&
                examScheduleRepository.existsRoomConflict(request.getRoomNumber(), request.getExamDate(), request.getStartTime(), request.getEndTime(), id)) {
            throw new DuplicateResourceException("Room conflict: The room is already occupied during this time slot.");
        }

        schedule.setExam(exam);
        schedule.setSchoolClass(schoolClass);
        schedule.setSubject(subject);
        schedule.setExamDate(request.getExamDate());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setMaxMarks(request.getMaxMarks());
        schedule.setPassingMarks(request.getPassingMarks());
        schedule.setRoomNumber(request.getRoomNumber());

        ExamSchedule updated = examScheduleRepository.save(schedule);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long id) {
        if (!examScheduleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Exam schedule not found with id: " + id);
        }
        examScheduleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamScheduleResponse> getSchedulesByExamId(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new ResourceNotFoundException("Exam not found");
        }
        return examScheduleRepository.findByExamId(examId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamScheduleResponse> getSchedulesByExamIdAndClassId(Long examId, Long classId) {
        return examScheduleRepository.findByExamIdAndSchoolClassId(examId, classId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ExamScheduleResponse getScheduleById(Long id) {
        ExamSchedule schedule = examScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule not found with id: " + id));
        return mapToResponse(schedule);
    }

    private ExamResponse mapToResponse(Exam exam) {
        return ExamResponse.builder()
                .id(exam.getId())
                .name(exam.getName())
                .type(exam.getType())
                .startDate(exam.getStartDate())
                .endDate(exam.getEndDate())
                .academicYear(exam.getAcademicYear())
                .status(exam.getStatus())
                .build();
    }

    private ExamScheduleResponse mapToResponse(ExamSchedule es) {
        return ExamScheduleResponse.builder()
                .id(es.getId())
                .examId(es.getExam().getId())
                .examName(es.getExam().getName())
                .classId(es.getSchoolClass().getId())
                .className(es.getSchoolClass().getName())
                .subjectId(es.getSubject().getId())
                .subjectName(es.getSubject().getName())
                .examDate(es.getExamDate())
                .startTime(es.getStartTime())
                .endTime(es.getEndTime())
                .maxMarks(es.getMaxMarks())
                .passingMarks(es.getPassingMarks())
                .roomNumber(es.getRoomNumber())
                .build();
    }
}

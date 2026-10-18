package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.RoleType;
import com.school.dto.request.BulkMarksRequest;
import com.school.dto.request.MarksRequest;
import com.school.dto.request.StudentMarksItem;
import com.school.dto.response.MarksResponse;
import com.school.exception.BadRequestException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ForbiddenException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.MarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarksServiceImpl implements MarksService {

    private final MarksRepository marksRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;

    @Override
    @Transactional
    public MarksResponse enterMarks(MarksRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        ExamSchedule schedule = examScheduleRepository.findById(request.getExamScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule not found with id: " + request.getExamScheduleId()));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        // Enforce teacher authorization validation
        validateTeacherAssignmentForMarks(currentUser, student, schedule);

        // If student is absent, obtained marks must be 0
        BigDecimal obtained = request.getObtainedMarks();
        String att = request.getAttendance() != null ? request.getAttendance() : "PRESENT";
        if ("ABSENT".equalsIgnoreCase(att)) {
            obtained = BigDecimal.ZERO;
        }

        // Maximum marks bound validation
        if (obtained.compareTo(BigDecimal.valueOf(schedule.getMaxMarks())) > 0) {
            throw new BadRequestException("Obtained marks (" + obtained + ") cannot exceed maximum marks (" + schedule.getMaxMarks() + ")");
        }

        // Check duplicate entry
        if (marksRepository.existsByStudentIdAndExamScheduleId(student.getId(), schedule.getId())) {
            throw new DuplicateResourceException("Marks have already been entered for student " + student.getFirstName() + " for this subject and exam.");
        }

        Marks marks = Marks.builder()
                .student(student)
                .examSchedule(schedule)
                .obtainedMarks(obtained)
                .remarks(request.getRemarks())
                .attendance(att)
                .gradedBy(currentUser)
                .build();

        Marks saved = marksRepository.save(marks);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public List<MarksResponse> enterBulkMarks(BulkMarksRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        ExamSchedule schedule = examScheduleRepository.findById(request.getExamScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule not found with id: " + request.getExamScheduleId()));

        List<MarksResponse> results = new ArrayList<>();

        for (StudentMarksItem item : request.getMarksList()) {
            Student student = studentRepository.findById(item.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + item.getStudentId()));

            // Enforce teacher authorization validation
            validateTeacherAssignmentForMarks(currentUser, student, schedule);

            BigDecimal obtained = item.getObtainedMarks();
            String att = item.getAttendance() != null ? item.getAttendance() : "PRESENT";
            if ("ABSENT".equalsIgnoreCase(att)) {
                obtained = BigDecimal.ZERO;
            }

            if (obtained.compareTo(BigDecimal.valueOf(schedule.getMaxMarks())) > 0) {
                throw new BadRequestException("Obtained marks (" + obtained + ") cannot exceed maximum marks (" + schedule.getMaxMarks() + ") for student " + student.getFirstName());
            }

            Optional<Marks> existing = marksRepository.findByStudentIdAndExamScheduleId(student.getId(), schedule.getId());
            Marks marks;

            if (existing.isPresent()) {
                marks = existing.get();
                marks.setObtainedMarks(obtained);
                marks.setRemarks(item.getRemarks());
                marks.setAttendance(att);
                marks.setGradedBy(currentUser);
            } else {
                marks = Marks.builder()
                        .student(student)
                        .examSchedule(schedule)
                        .obtainedMarks(obtained)
                        .remarks(item.getRemarks())
                        .attendance(att)
                        .gradedBy(currentUser)
                        .build();
            }

            Marks saved = marksRepository.save(marks);
            results.add(mapToResponse(saved));
        }

        return results;
    }

    @Override
    @Transactional
    public MarksResponse updateMarks(Long id, MarksRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        Marks marks = marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks entry not found with id: " + id));

        ExamSchedule schedule = examScheduleRepository.findById(request.getExamScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule not found with id: " + request.getExamScheduleId()));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        // Enforce teacher authorization validation
        validateTeacherAssignmentForMarks(currentUser, student, schedule);

        BigDecimal obtained = request.getObtainedMarks();
        String att = request.getAttendance() != null ? request.getAttendance() : "PRESENT";
        if ("ABSENT".equalsIgnoreCase(att)) {
            obtained = BigDecimal.ZERO;
        }

        if (obtained.compareTo(BigDecimal.valueOf(schedule.getMaxMarks())) > 0) {
            throw new BadRequestException("Obtained marks (" + obtained + ") cannot exceed maximum marks (" + schedule.getMaxMarks() + ")");
        }

        if (marksRepository.existsByStudentIdAndExamScheduleIdAndIdNot(student.getId(), schedule.getId(), id)) {
            throw new DuplicateResourceException("Marks entry already exists for student " + student.getFirstName() + " for this subject and exam.");
        }

        marks.setStudent(student);
        marks.setExamSchedule(schedule);
        marks.setObtainedMarks(obtained);
        marks.setRemarks(request.getRemarks());
        marks.setAttendance(att);
        marks.setGradedBy(currentUser);

        Marks updated = marksRepository.save(marks);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteMarks(Long id) {
        if (!marksRepository.existsById(id)) {
            throw new ResourceNotFoundException("Marks entry not found with id: " + id);
        }
        marksRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public MarksResponse getMarksById(Long id) {
        Marks marks = marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks entry not found with id: " + id));
        return mapToResponse(marks);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getMarksByStudentAndExam(Long studentId, Long examId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }
        return marksRepository.findByStudentIdAndExamScheduleExamId(studentId, examId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getMarksByScheduleId(Long examScheduleId) {
        if (!examScheduleRepository.existsById(examScheduleId)) {
            throw new ResourceNotFoundException("Exam schedule not found");
        }
        return marksRepository.findByExamScheduleId(examScheduleId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getClassExamMarks(Long examId, Long classId) {
        return marksRepository.findByExamScheduleExamIdAndExamScheduleSchoolClassId(examId, classId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public String calculateGrade(double percentage) {
        if (percentage >= 95.0) return "A+";
        if (percentage >= 90.0) return "A";
        if (percentage >= 85.0) return "B+";
        if (percentage >= 80.0) return "B";
        if (percentage >= 70.0) return "C";
        if (percentage >= 60.0) return "D";
        return "F";
    }

    private void validateTeacherAssignmentForMarks(User user, Student student, ExamSchedule schedule) {
        boolean isTeacher = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_TEACHER);

        if (isTeacher) {
            Teacher teacher = teacherRepository.findByUserUsername(user.getUsername())
                    .orElseThrow(() -> new ForbiddenException("Teacher profile not found for logged in user."));

            // Check if teacher is assigned to student's class, section and subject
            boolean isAssigned = teacherSubjectRepository.existsByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(
                    teacher.getId(), 
                    schedule.getSubject().getId(), 
                    student.getSchoolClass().getId(), 
                    student.getSection().getId()
            );

            if (!isAssigned) {
                throw new ForbiddenException("Access Denied: You are not authorized to enter marks for this student's class, section, or subject.");
            }
        }
    }

    private MarksResponse mapToResponse(Marks m) {
        BigDecimal maxMarks = BigDecimal.valueOf(m.getExamSchedule().getMaxMarks());
        double percentage = m.getObtainedMarks().divide(maxMarks, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
        
        String grade = calculateGrade(percentage);
        
        String passStatus = m.getObtainedMarks().compareTo(BigDecimal.valueOf(m.getExamSchedule().getPassingMarks())) >= 0 ? 
                "PASS" : "FAIL";

        String gradedByName = m.getGradedBy() != null ? m.getGradedBy().getUsername() : null;

        return MarksResponse.builder()
                .id(m.getId())
                .studentId(m.getStudent().getId())
                .studentName(m.getStudent().getFirstName() + " " + m.getStudent().getLastName())
                .admissionNumber(m.getStudent().getAdmissionNumber())
                .rollNumber(m.getStudent().getRollNumber())
                .examScheduleId(m.getExamSchedule().getId())
                .examName(m.getExamSchedule().getExam().getName())
                .className(m.getStudent().getSchoolClass().getName())
                .subjectName(m.getExamSchedule().getSubject().getName())
                .maxMarks(m.getExamSchedule().getMaxMarks())
                .passingMarks(m.getExamSchedule().getPassingMarks())
                .obtainedMarks(m.getObtainedMarks())
                .remarks(m.getRemarks())
                .attendance(m.getAttendance())
                .percentage(percentage)
                .grade(grade)
                .passStatus(passStatus)
                .gradedById(m.getGradedBy() != null ? m.getGradedBy().getId() : null)
                .gradedByName(gradedByName)
                .build();
    }
}

package com.school.service.impl;

import com.school.entity.*;
import com.school.enums.AttendanceStatus;
import com.school.enums.RoleType;
import com.school.dto.request.AttendanceRequest;
import com.school.dto.request.BulkAttendanceRequest;
import com.school.dto.request.StudentAttendanceItem;
import com.school.dto.request.TeacherAttendanceRequest;
import com.school.dto.response.AttendancePercentageResponse;
import com.school.dto.response.AttendanceResponse;
import com.school.dto.response.TeacherAttendanceResponse;
import com.school.exception.BadRequestException;
import com.school.exception.ForbiddenException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.*;
import com.school.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final TeacherAttendanceRepository teacherAttendanceRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SectionRepository sectionRepository;

    @Override
    @Transactional
    public AttendanceResponse markStudentAttendance(AttendanceRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        // Enforce teacher assignment validation
        validateTeacherAssignmentForAttendance(currentUser, student.getSchoolClass().getId(), student.getSection().getId());

        // Check duplicate or update existing
        Optional<Attendance> existing = attendanceRepository.findByStudentIdAndDate(student.getId(), request.getDate());
        Attendance attendance;
        
        if (existing.isPresent()) {
            attendance = existing.get();
            attendance.setStatus(request.getStatus());
            attendance.setRemarks(request.getRemarks());
            attendance.setMarkedBy(currentUser);
        } else {
            attendance = Attendance.builder()
                    .student(student)
                    .date(request.getDate())
                    .status(request.getStatus())
                    .remarks(request.getRemarks())
                    .markedBy(currentUser)
                    .build();
        }

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public List<AttendanceResponse> markBulkStudentAttendance(BulkAttendanceRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        // Enforce teacher assignment validation
        validateTeacherAssignmentForAttendance(currentUser, request.getClassId(), request.getSectionId());

        List<AttendanceResponse> results = new ArrayList<>();

        for (StudentAttendanceItem item : request.getAttendances()) {
            Student student = studentRepository.findById(item.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + item.getStudentId()));

            // Verify student belongs to request class and section
            if (!student.getSchoolClass().getId().equals(request.getClassId()) ||
                    !student.getSection().getId().equals(request.getSectionId())) {
                throw new BadRequestException("Student " + student.getFirstName() + " does not belong to the selected class/section.");
            }

            Optional<Attendance> existing = attendanceRepository.findByStudentIdAndDate(student.getId(), request.getDate());
            Attendance attendance;

            if (existing.isPresent()) {
                attendance = existing.get();
                attendance.setStatus(item.getStatus());
                attendance.setRemarks(item.getRemarks());
                attendance.setMarkedBy(currentUser);
            } else {
                attendance = Attendance.builder()
                        .student(student)
                        .date(request.getDate())
                        .status(item.getStatus())
                        .remarks(item.getRemarks())
                        .markedBy(currentUser)
                        .build();
            }

            Attendance saved = attendanceRepository.save(attendance);
            results.add(mapToResponse(saved));
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getStudentAttendanceReport(Long studentId, LocalDate startDate, LocalDate endDate) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }
        return attendanceRepository.findByStudentIdAndDateBetween(studentId, startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getSectionAttendance(Long classId, Long sectionId, LocalDate date) {
        return attendanceRepository.findByStudentSchoolClassIdAndStudentSectionIdAndDate(classId, sectionId, date).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendancePercentageResponse getStudentAttendancePercentage(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        long totalDays = attendanceRepository.countByStudentId(studentId);
        if (totalDays == 0) {
            return AttendancePercentageResponse.builder()
                    .studentId(studentId)
                    .studentName(student.getFirstName() + " " + student.getLastName())
                    .totalDays(0)
                    .presentDays(0)
                    .attendancePercentage(100.0)
                    .build();
        }

        long present = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        long late = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.LATE);
        long halfDay = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.HALF_DAY);

        // Standard calculation: present + late + halfDay * 0.5
        double presentEquivalent = present + late + (halfDay * 0.5);
        double percentage = (presentEquivalent / totalDays) * 100.0;
        
        // Round to two decimal places
        percentage = Math.round(percentage * 100.0) / 100.0;

        return AttendancePercentageResponse.builder()
                .studentId(studentId)
                .studentName(student.getFirstName() + " " + student.getLastName())
                .totalDays(totalDays)
                .presentDays(present)
                .attendancePercentage(percentage)
                .build();
    }

    @Override
    @Transactional
    public TeacherAttendanceResponse markTeacherAttendance(TeacherAttendanceRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user context invalid"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        Optional<TeacherAttendance> existing = teacherAttendanceRepository.findByTeacherIdAndDate(teacher.getId(), request.getDate());
        TeacherAttendance ta;

        if (existing.isPresent()) {
            ta = existing.get();
            ta.setStatus(request.getStatus());
            ta.setRemarks(request.getRemarks());
            ta.setMarkedBy(currentUser);
        } else {
            ta = TeacherAttendance.builder()
                    .teacher(teacher)
                    .date(request.getDate())
                    .status(request.getStatus())
                    .remarks(request.getRemarks())
                    .markedBy(currentUser)
                    .build();
        }

        TeacherAttendance saved = teacherAttendanceRepository.save(ta);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherAttendanceResponse> getTeacherAttendanceReport(Long teacherId, LocalDate startDate, LocalDate endDate) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found");
        }
        return teacherAttendanceRepository.findByTeacherIdAndDateBetween(teacherId, startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void validateTeacherAssignmentForAttendance(User user, Long classId, Long sectionId) {
        boolean isTeacher = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_TEACHER);

        if (isTeacher) {
            Teacher teacher = teacherRepository.findByUserUsername(user.getUsername())
                    .orElseThrow(() -> new ForbiddenException("Teacher profile not found for logged in user."));

            // Check if this teacher is assigned to teach in this class & section
            List<TeacherSubject> assignments = teacherSubjectRepository.findByTeacherIdAndSchoolClassIdAndSectionId(
                    teacher.getId(), classId, sectionId);

            // Also check if the teacher is the class teacher or section teacher as backup
            boolean isClassTeacher = schoolClassRepository.findById(classId)
                    .map(c -> c.getClassTeacher() != null && c.getClassTeacher().getId().equals(teacher.getId()))
                    .orElse(false);

            boolean isSectionTeacher = sectionRepository.findById(sectionId)
                    .map(s -> s.getSectionTeacher() != null && s.getSectionTeacher().getId().equals(teacher.getId()))
                    .orElse(false);

            if (assignments.isEmpty() && !isClassTeacher && !isSectionTeacher) {
                throw new ForbiddenException("Access Denied: Teachers can only mark attendance for classes or sections they are assigned to.");
            }
        }
    }

    private AttendanceResponse mapToResponse(Attendance a) {
        String markedByName = a.getMarkedBy() != null ? a.getMarkedBy().getUsername() : null;
        return AttendanceResponse.builder()
                .id(a.getId())
                .studentId(a.getStudent().getId())
                .studentName(a.getStudent().getFirstName() + " " + a.getStudent().getLastName())
                .admissionNumber(a.getStudent().getAdmissionNumber())
                .rollNumber(a.getStudent().getRollNumber())
                .date(a.getDate())
                .status(a.getStatus())
                .remarks(a.getRemarks())
                .markedById(a.getMarkedBy() != null ? a.getMarkedBy().getId() : null)
                .markedByName(markedByName)
                .build();
    }

    private TeacherAttendanceResponse mapToResponse(TeacherAttendance ta) {
        String markedByName = ta.getMarkedBy() != null ? ta.getMarkedBy().getUsername() : null;
        return TeacherAttendanceResponse.builder()
                .id(ta.getId())
                .teacherId(ta.getTeacher().getId())
                .teacherName(ta.getTeacher().getFirstName() + " " + ta.getTeacher().getLastName())
                .employeeId(ta.getTeacher().getEmployeeId())
                .date(ta.getDate())
                .status(ta.getStatus())
                .remarks(ta.getRemarks())
                .markedById(ta.getMarkedBy() != null ? ta.getMarkedBy().getId() : null)
                .markedByName(markedByName)
                .build();
    }
}

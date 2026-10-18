package com.school.service.impl;

import com.school.dto.response.AdminDashboardResponse;
import com.school.entity.TeacherAttendance;
import com.school.enums.AttendanceStatus;
import com.school.repository.*;
import com.school.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AttendanceRepository attendanceRepository;
    private final TeacherAttendanceRepository teacherAttendanceRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final NoticeRepository noticeRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboardStats() {
        LocalDate today = LocalDate.now();

        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalParents = parentRepository.count();
        long totalClasses = schoolClassRepository.count();

        // Today's student attendance
        long totalStudentMarked = attendanceRepository.countByDate(today);
        double studentAttPct = 0.0;
        if (totalStudentMarked > 0) {
            long presentCount = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.PRESENT);
            long lateCount = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.LATE);
            long halfDayCount = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.HALF_DAY);
            studentAttPct = ((double) (presentCount + lateCount + halfDayCount) / totalStudentMarked) * 100.0;
        }

        // Today's teacher attendance
        List<TeacherAttendance> teacherAttendanceList = teacherAttendanceRepository.findByDate(today);
        double teacherAttPct = 0.0;
        if (!teacherAttendanceList.isEmpty()) {
            long presentTeachers = teacherAttendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.PRESENT || 
                                 a.getStatus() == AttendanceStatus.LATE || 
                                 a.getStatus() == AttendanceStatus.HALF_DAY)
                    .count();
            teacherAttPct = ((double) presentTeachers / teacherAttendanceList.size()) * 100.0;
        }

        // Financial metrics
        BigDecimal totalFeeCollected = studentFeeRepository.sumTotalFeeCollection();
        if (totalFeeCollected == null) {
            totalFeeCollected = BigDecimal.ZERO;
        }

        BigDecimal totalOutstandingFee = studentFeeRepository.sumTotalPendingFee();
        if (totalOutstandingFee == null) {
            totalOutstandingFee = BigDecimal.ZERO;
        }

        // Active bulletin notice count
        long activeNoticeCount = noticeRepository.findAll().stream()
                .filter(n -> n.getExpiryDate().isAfter(today) || n.getExpiryDate().isEqual(today))
                .count();

        return AdminDashboardResponse.builder()
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalParents(totalParents)
                .totalClasses(totalClasses)
                .todayStudentAttendancePercentage(Math.round(studentAttPct * 100.0) / 100.0)
                .todayTeacherAttendancePercentage(Math.round(teacherAttPct * 100.0) / 100.0)
                .totalFeeCollected(totalFeeCollected)
                .totalOutstandingFee(totalOutstandingFee)
                .activeNoticeCount(activeNoticeCount)
                .build();
    }
}

package com.school.repository;

import com.school.entity.TeacherAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherAttendanceRepository extends JpaRepository<TeacherAttendance, Long> {
    Optional<TeacherAttendance> findByTeacherIdAndDate(Long teacherId, LocalDate date);
    boolean existsByTeacherIdAndDate(Long teacherId, LocalDate date);
    List<TeacherAttendance> findByTeacherIdAndDateBetween(Long teacherId, LocalDate startDate, LocalDate endDate);
    List<TeacherAttendance> findByDate(LocalDate date);
}

package com.school.repository;

import com.school.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarksRepository extends JpaRepository<Marks, Long> {
    Optional<Marks> findByStudentIdAndExamScheduleId(Long studentId, Long examScheduleId);
    boolean existsByStudentIdAndExamScheduleId(Long studentId, Long examScheduleId);
    boolean existsByStudentIdAndExamScheduleIdAndIdNot(Long studentId, Long examScheduleId, Long id);
    
    List<Marks> findByStudentIdAndExamScheduleExamId(Long studentId, Long examId);
    List<Marks> findByExamScheduleId(Long examScheduleId);
    List<Marks> findByExamScheduleExamIdAndExamScheduleSchoolClassId(Long examId, Long classId);
    List<Marks> findByStudentId(Long studentId);
}

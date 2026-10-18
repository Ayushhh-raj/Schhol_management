package com.school.repository;

import com.school.entity.Exam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    Page<Exam> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<Exam> findByAcademicYear(String academicYear);
    List<Exam> findByStatus(com.school.enums.ExamStatus status);
}

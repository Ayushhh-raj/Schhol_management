package com.school.repository;

import com.school.entity.ReportCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportCardRepository extends JpaRepository<ReportCard, Long> {
    Optional<ReportCard> findByStudentIdAndExamId(Long studentId, Long examId);
    boolean existsByStudentIdAndExamId(Long studentId, Long examId);
    List<ReportCard> findByStudentId(Long studentId);
    List<ReportCard> findByExamId(Long examId);
}

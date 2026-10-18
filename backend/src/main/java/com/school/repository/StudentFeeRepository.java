package com.school.repository;

import com.school.entity.StudentFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    List<StudentFee> findByStudentId(Long studentId);
    Optional<StudentFee> findByStudentIdAndFeeStructureId(Long studentId, Long feeStructureId);
    boolean existsByStudentIdAndFeeStructureId(Long studentId, Long feeStructureId);
    List<StudentFee> findByStudentSchoolClassId(Long classId);

    // Dashboard metrics aggregations
    @Query("SELECT SUM(sf.paidAmount) FROM StudentFee sf")
    BigDecimal sumTotalFeeCollection();

    @Query("SELECT SUM(sf.pendingAmount) FROM StudentFee sf")
    BigDecimal sumTotalPendingFee();
}

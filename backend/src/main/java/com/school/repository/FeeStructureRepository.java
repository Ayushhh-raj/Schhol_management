package com.school.repository;

import com.school.entity.FeeStructure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    Page<FeeStructure> findByFeeNameContainingIgnoreCase(String feeName, Pageable pageable);
    List<FeeStructure> findBySchoolClassIdAndAcademicYear(Long classId, String academicYear);
    List<FeeStructure> findByAcademicYear(String academicYear);
}

package com.school.repository;

import com.school.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByAdmissionNumber(String admissionNumber);
    boolean existsByAdmissionNumber(String admissionNumber);
    boolean existsBySchoolClassIdAndSectionIdAndRollNumber(Long classId, Long sectionId, String rollNumber);
    boolean existsBySchoolClassIdAndSectionIdAndRollNumberAndIdNot(Long classId, Long sectionId, String rollNumber, Long id);
    
    long countBySchoolClassId(Long classId);
    long countBySectionId(Long sectionId);
    long countByParentId(Long parentId);
    
    List<Student> findBySchoolClassIdAndSectionId(Long classId, Long sectionId);
    List<Student> findByParentId(Long parentId);
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByUserUsername(String username);
}

package com.school.repository;

import com.school.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySchoolClassIdAndSectionId(Long classId, Long sectionId);
    List<Assignment> findByTeacherId(Long teacherId);
    List<Assignment> findBySchoolClassIdAndSectionIdAndSubjectId(Long classId, Long sectionId, Long subjectId);
}

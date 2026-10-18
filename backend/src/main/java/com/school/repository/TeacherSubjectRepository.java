package com.school.repository;

import com.school.entity.TeacherSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {
    List<TeacherSubject> findByTeacherId(Long teacherId);
    List<TeacherSubject> findBySchoolClassIdAndSectionId(Long classId, Long sectionId);
    List<TeacherSubject> findByTeacherIdAndSchoolClassIdAndSectionId(Long teacherId, Long classId, Long sectionId);
    boolean existsByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(Long teacherId, Long subjectId, Long classId, Long sectionId);
    Optional<TeacherSubject> findByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(Long teacherId, Long subjectId, Long classId, Long sectionId);
}

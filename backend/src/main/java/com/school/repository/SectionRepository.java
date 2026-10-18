package com.school.repository;

import com.school.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    Optional<Section> findBySchoolClassIdAndCode(Long classId, String code);
    boolean existsBySchoolClassIdAndCode(Long classId, String code);
    List<Section> findBySchoolClassId(Long classId);
}

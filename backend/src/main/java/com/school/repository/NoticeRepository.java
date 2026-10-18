package com.school.repository;

import com.school.entity.Notice;
import com.school.enums.NoticeAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {
    Page<Notice> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("SELECT n FROM Notice n WHERE n.expiryDate >= :date AND " +
           "(n.targetAudience = 'ALL' OR n.targetAudience = :audience OR " +
           "(n.targetAudience = 'CLASS_SPECIFIC' AND n.schoolClass.id = :classId))")
    List<Notice> findActiveNoticesForUser(@Param("date") LocalDate date, 
                                          @Param("audience") NoticeAudience audience, 
                                          @Param("classId") Long classId);

    @Query("SELECT n FROM Notice n WHERE n.expiryDate >= :date AND n.targetAudience = 'ALL'")
    List<Notice> findActiveGeneralNotices(@Param("date") LocalDate date);
}

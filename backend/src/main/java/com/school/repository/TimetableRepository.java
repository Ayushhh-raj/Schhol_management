package com.school.repository;

import com.school.entity.Timetable;
import com.school.enums.SchoolDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySchoolClassIdAndSectionId(Long classId, Long sectionId);
    List<Timetable> findByTeacherId(Long teacherId);
    List<Timetable> findBySchoolClassIdAndSectionIdAndDayOfWeek(Long classId, Long sectionId, SchoolDay dayOfWeek);

    boolean existsBySchoolClassIdAndSectionIdAndDayOfWeekAndPeriodNumber(Long classId, Long sectionId, SchoolDay dayOfWeek, Integer periodNumber);
    boolean existsBySchoolClassIdAndSectionIdAndDayOfWeekAndPeriodNumberAndIdNot(Long classId, Long sectionId, SchoolDay dayOfWeek, Integer periodNumber, Long id);

    boolean existsByTeacherIdAndDayOfWeekAndPeriodNumber(Long teacherId, SchoolDay dayOfWeek, Integer periodNumber);
    boolean existsByTeacherIdAndDayOfWeekAndPeriodNumberAndIdNot(Long teacherId, SchoolDay dayOfWeek, Integer periodNumber, Long id);

    @Query("SELECT COUNT(t) > 0 FROM Timetable t WHERE t.schoolClass.id = :classId AND t.section.id = :sectionId AND t.dayOfWeek = :day AND " +
           "((t.startTime < :endTime AND t.endTime > :startTime)) AND (:id IS NULL OR t.id != :id)")
    boolean existsClassTimeOverlap(@Param("classId") Long classId, @Param("sectionId") Long sectionId, @Param("day") SchoolDay day,
                                   @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                                   @Param("id") Long id);

    @Query("SELECT COUNT(t) > 0 FROM Timetable t WHERE t.teacher.id = :teacherId AND t.dayOfWeek = :day AND " +
           "((t.startTime < :endTime AND t.endTime > :startTime)) AND (:id IS NULL OR t.id != :id)")
    boolean existsTeacherTimeOverlap(@Param("teacherId") Long teacherId, @Param("day") SchoolDay day,
                                     @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                                     @Param("id") Long id);
}

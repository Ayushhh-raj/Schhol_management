package com.school.repository;

import com.school.entity.ExamSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    List<ExamSchedule> findByExamId(Long examId);
    List<ExamSchedule> findByExamIdAndSchoolClassId(Long examId, Long classId);
    Optional<ExamSchedule> findByExamIdAndSchoolClassIdAndSubjectId(Long examId, Long classId, Long subjectId);
    boolean existsByExamIdAndSchoolClassIdAndSubjectId(Long examId, Long classId, Long subjectId);
    boolean existsByExamIdAndSchoolClassIdAndSubjectIdAndIdNot(Long examId, Long classId, Long subjectId, Long id);

    @Query("SELECT COUNT(es) > 0 FROM ExamSchedule es WHERE es.schoolClass.id = :classId AND es.examDate = :date AND " +
           "((es.startTime < :endTime AND es.endTime > :startTime)) AND (:id IS NULL OR es.id != :id)")
    boolean existsClassConflict(@Param("classId") Long classId, @Param("date") LocalDate date, 
                                 @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                                 @Param("id") Long id);

    @Query("SELECT COUNT(es) > 0 FROM ExamSchedule es WHERE es.roomNumber = :room AND es.examDate = :date AND " +
           "((es.startTime < :endTime AND es.endTime > :startTime)) AND (:id IS NULL OR es.id != :id)")
    boolean existsRoomConflict(@Param("room") String room, @Param("date") LocalDate date, 
                                @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                                @Param("id") Long id);
}

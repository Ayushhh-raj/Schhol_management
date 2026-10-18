package com.school.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "report_cards",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "exam_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "total_obtained_marks", nullable = false, precision = 7, scale = 2)
    private BigDecimal totalObtainedMarks;

    @Column(name = "total_max_marks", nullable = false, precision = 7, scale = 2)
    private BigDecimal totalMaxMarks;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;

    @Column(nullable = false, length = 5)
    private String grade;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PASS";

    @Column(name = "principal_remarks", length = 255)
    private String principalRemarks;

    @Column(name = "teacher_remarks", length = 255)
    private String teacherRemarks;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

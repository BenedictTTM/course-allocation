package com.example.allocation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity class representing an Enrollment (student allocation to a course).
 * Tracks the relationship between students and courses with status management.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "course_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EnrollmentStatus status = EnrollmentStatus.REQUESTED;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Check if this enrollment is active (enrolled or waitlisted).
     * 
     * @return true if status is ENROLLED or WAITLISTED
     */
    public boolean isActive() {
        return status == EnrollmentStatus.ENROLLED || status == EnrollmentStatus.WAITLISTED;
    }

    /**
     * Check if this enrollment is enrolled.
     * 
     * @return true if status is ENROLLED
     */
    public boolean isEnrolled() {
        return status == EnrollmentStatus.ENROLLED;
    }

    /**
     * Check if this enrollment is waitlisted.
     * 
     * @return true if status is WAITLISTED
     */
    public boolean isWaitlisted() {
        return status == EnrollmentStatus.WAITLISTED;
    }
}

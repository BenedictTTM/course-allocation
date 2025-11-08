package com.example.allocation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing a Course in the system.
 * Courses have capacity limits and can have prerequisites.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    @NotBlank(message = "Course code is required")
    @Pattern(regexp = "^[A-Z]{2,4}\\d{3,4}$", message = "Course code must follow format like CS101 or MATH1234")
    private String code;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Course title is required")
    @Size(max = 200, message = "Course title must not exceed 200 characters")
    private String title;

    @Column(length = 1000)
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Column(nullable = false)
    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 6, message = "Credits cannot exceed 6")
    private Integer credits;

    @Column(nullable = false)
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 500, message = "Capacity cannot exceed 500")
    private Integer capacity;

    @Column(length = 500)
    @Size(max = 500, message = "Schedule must not exceed 500 characters")
    private String schedule;

    @ManyToMany
    @JoinTable(
        name = "course_prerequisites",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "prerequisite_id")
    )
    @Builder.Default
    private Set<Course> prerequisites = new HashSet<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Enrollment> enrollments = new HashSet<>();

    /**
     * Get current count of enrolled students (excluding waitlisted/dropped).
     * 
     * @return number of enrolled students
     */
    public long getEnrolledCount() {
        return enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ENROLLED)
                .count();
    }

    /**
     * Check if course has available capacity.
     * 
     * @return true if there are available seats
     */
    public boolean hasAvailableCapacity() {
        return getEnrolledCount() < capacity;
    }

    /**
     * Get count of students on waitlist.
     * 
     * @return number of waitlisted students
     */
    public long getWaitlistCount() {
        return enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.WAITLISTED)
                .count();
    }

    /**
     * Check if a student has completed all prerequisites for this course.
     * 
     * @param student the student to check
     * @return true if all prerequisites are met
     */
    public boolean hasMetPrerequisites(Student student) {
        if (prerequisites == null || prerequisites.isEmpty()) {
            return true;
        }
        
        Set<Long> completedCourseIds = student.getEnrollments().stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ENROLLED)
                .map(e -> e.getCourse().getId())
                .collect(java.util.stream.Collectors.toSet());
        
        return prerequisites.stream()
                .allMatch(prereq -> completedCourseIds.contains(prereq.getId()));
    }
}

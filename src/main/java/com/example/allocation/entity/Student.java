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
 * Entity class representing a Student in the system.
 * Students can enroll in courses subject to credit limits and course capacity.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    @NotBlank(message = "Student number is required")
    @Size(min = 5, max = 50, message = "Student number must be between 5 and 50 characters")
    private String studentNumber;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @Column(nullable = false, unique = true, length = 255)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Column(nullable = false)
    @Min(value = 1, message = "Max credits must be at least 1")
    @Max(value = 30, message = "Max credits cannot exceed 30")
    @Builder.Default
    private Integer maxCredits = 18;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Enrollment> enrollments = new HashSet<>();

    /**
     * Calculate total enrolled credits for this student.
     * Only counts enrollments with ENROLLED status.
     * 
     * @return total enrolled credits
     */
    public int getTotalEnrolledCredits() {
        return enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ENROLLED)
                .mapToInt(e -> e.getCourse().getCredits())
                .sum();
    }

    /**
     * Check if student can enroll in additional credits.
     * 
     * @param additionalCredits credits to add
     * @return true if enrollment would not exceed maxCredits
     */
    public boolean canEnrollInCredits(int additionalCredits) {
        return getTotalEnrolledCredits() + additionalCredits <= maxCredits;
    }
}

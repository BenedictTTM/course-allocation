package com.example.allocation.dto;

import com.example.allocation.entity.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for enrollment response.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentResponseDTO {

    private Long id;
    private Long studentId;
    private String studentNumber;
    private String studentName;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private Integer courseCredits;
    private EnrollmentStatus status;
    private LocalDateTime createdAt;
}

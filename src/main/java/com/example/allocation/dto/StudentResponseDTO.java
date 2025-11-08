package com.example.allocation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for student response.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponseDTO {

    private Long id;
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String email;
    private Integer maxCredits;
    private Integer totalEnrolledCredits;
}

package com.example.allocation.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new student.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCreateDTO {

    @NotBlank(message = "Student number is required")
    @Size(min = 5, max = 50, message = "Student number must be between 5 and 50 characters")
    private String studentNumber;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Min(value = 1, message = "Max credits must be at least 1")
    @Max(value = 30, message = "Max credits cannot exceed 30")
    private Integer maxCredits;
}

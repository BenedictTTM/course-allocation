package com.example.allocation.dto;

import com.example.allocation.entity.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating enrollment status.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private EnrollmentStatus status;
}

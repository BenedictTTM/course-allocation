package com.example.allocation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO for course response.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponseDTO {

    private Long id;
    private String code;
    private String title;
    private String description;
    private Integer credits;
    private Integer capacity;
    private String schedule;
    private Long enrolledCount;
    private Long waitlistCount;
    private Set<String> prerequisiteCodes;
}

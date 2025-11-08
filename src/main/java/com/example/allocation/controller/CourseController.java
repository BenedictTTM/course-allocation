package com.example.allocation.controller;

import com.example.allocation.dto.CourseCreateDTO;
import com.example.allocation.dto.CourseResponseDTO;
import com.example.allocation.dto.CourseUpdateDTO;
import com.example.allocation.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Course operations.
 * Provides endpoints for course CRUD operations.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * Create a new course.
     * POST /api/courses
     * 
     * @param dto course creation data
     * @return created course
     */
    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(@Valid @RequestBody CourseCreateDTO dto) {
        CourseResponseDTO created = courseService.createCourse(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Get all courses with pagination and optional filtering.
     * GET /api/courses?code=CS&title=Intro
     * 
     * @param code optional code filter
     * @param title optional title filter
     * @param pageable pagination parameters
     * @return page of courses
     */
    @GetMapping
    public ResponseEntity<Page<CourseResponseDTO>> getAllCourses(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String title,
            @PageableDefault(size = 20, sort = "code", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<CourseResponseDTO> courses = courseService.getAllCourses(code, title, pageable);
        return ResponseEntity.ok(courses);
    }

    /**
     * Get course by ID.
     * GET /api/courses/{id}
     * 
     * @param id course ID
     * @return course details with enrollment count
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> getCourseById(@PathVariable Long id) {
        CourseResponseDTO course = courseService.getCourseById(id);
        return ResponseEntity.ok(course);
    }

    /**
     * Update course.
     * PUT /api/courses/{id}
     * 
     * @param id course ID
     * @param dto update data
     * @return updated course
     */
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> updateCourse(
            @PathVariable Long id, 
            @Valid @RequestBody CourseUpdateDTO dto) {
        CourseResponseDTO updated = courseService.updateCourse(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete course.
     * DELETE /api/courses/{id}
     * 
     * @param id course ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}

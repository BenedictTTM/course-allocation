package com.example.allocation.controller;

import com.example.allocation.dto.EnrollmentCreateDTO;
import com.example.allocation.dto.EnrollmentResponseDTO;
import com.example.allocation.dto.EnrollmentStatusUpdateDTO;
import com.example.allocation.entity.EnrollmentStatus;
import com.example.allocation.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Enrollment operations.
 * Provides endpoints for student course allocation.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    /**
     * Create a new enrollment (student enrolls in course).
     * POST /api/enrollments
     * Body: { "studentId": 1, "courseId": 2 }
     * 
     * @param dto enrollment creation data
     * @return created enrollment with status (ENROLLED or WAITLISTED)
     */
    @PostMapping
    public ResponseEntity<EnrollmentResponseDTO> createEnrollment(@Valid @RequestBody EnrollmentCreateDTO dto) {
        EnrollmentResponseDTO created = enrollmentService.createEnrollment(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Get all enrollments with optional filtering.
     * GET /api/enrollments?studentId=1&courseId=2&status=ENROLLED
     * 
     * @param studentId optional student ID filter
     * @param courseId optional course ID filter
     * @param status optional status filter
     * @param pageable pagination parameters
     * @return page of enrollments
     */
    @GetMapping
    public ResponseEntity<Page<EnrollmentResponseDTO>> getAllEnrollments(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) EnrollmentStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<EnrollmentResponseDTO> enrollments = enrollmentService.getAllEnrollments(
            studentId, courseId, status, pageable);
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Get enrollment by ID.
     * GET /api/enrollments/{id}
     * 
     * @param id enrollment ID
     * @return enrollment details
     */
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponseDTO> getEnrollmentById(@PathVariable Long id) {
        EnrollmentResponseDTO enrollment = enrollmentService.getEnrollmentById(id);
        return ResponseEntity.ok(enrollment);
    }

    /**
     * Update enrollment status (admin action).
     * PUT /api/enrollments/{id}/status
     * Body: { "status": "ENROLLED" }
     * 
     * @param id enrollment ID
     * @param dto status update data
     * @return updated enrollment
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<EnrollmentResponseDTO> updateEnrollmentStatus(
            @PathVariable Long id,
            @Valid @RequestBody EnrollmentStatusUpdateDTO dto) {
        EnrollmentResponseDTO updated = enrollmentService.updateEnrollmentStatus(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete enrollment (drop course).
     * DELETE /api/enrollments/{id}
     * Automatically promotes first waitlisted student if seat becomes available.
     * 
     * @param id enrollment ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all courses for a student.
     * GET /api/students/{id}/courses
     * 
     * @param id student ID
     * @return list of student's enrollments
     */
    @GetMapping("/students/{id}/courses")
    public ResponseEntity<List<EnrollmentResponseDTO>> getStudentCourses(@PathVariable Long id) {
        List<EnrollmentResponseDTO> enrollments = enrollmentService.getStudentCourses(id);
        return ResponseEntity.ok(enrollments);
    }

    /**
     * Get all students for a course.
     * GET /api/courses/{id}/students
     * 
     * @param id course ID
     * @return list of course's enrollments
     */
    @GetMapping("/courses/{id}/students")
    public ResponseEntity<List<EnrollmentResponseDTO>> getCourseStudents(@PathVariable Long id) {
        List<EnrollmentResponseDTO> enrollments = enrollmentService.getCourseStudents(id);
        return ResponseEntity.ok(enrollments);
    }
}

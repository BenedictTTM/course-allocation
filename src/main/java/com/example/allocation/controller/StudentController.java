package com.example.allocation.controller;

import com.example.allocation.dto.StudentCreateDTO;
import com.example.allocation.dto.StudentResponseDTO;
import com.example.allocation.dto.StudentUpdateDTO;
import com.example.allocation.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Student operations.
 * Provides endpoints for student CRUD operations.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * Create a new student.
     * POST /api/students
     * 
     * @param dto student creation data
     * @return created student
     */
    @PostMapping
    public ResponseEntity<StudentResponseDTO> createStudent(@Valid @RequestBody StudentCreateDTO dto) {
        StudentResponseDTO created = studentService.createStudent(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Get all students with pagination.
     * GET /api/students
     * 
     * @param pageable pagination parameters
     * @return page of students
     */
    @GetMapping
    public ResponseEntity<Page<StudentResponseDTO>> getAllStudents(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<StudentResponseDTO> students = studentService.getAllStudents(pageable);
        return ResponseEntity.ok(students);
    }

    /**
     * Get student by ID.
     * GET /api/students/{id}
     * 
     * @param id student ID
     * @return student details
     */
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(@PathVariable Long id) {
        StudentResponseDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    /**
     * Update student.
     * PUT /api/students/{id}
     * 
     * @param id student ID
     * @param dto update data
     * @return updated student
     */
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable Long id, 
            @Valid @RequestBody StudentUpdateDTO dto) {
        StudentResponseDTO updated = studentService.updateStudent(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete student.
     * DELETE /api/students/{id}
     * 
     * @param id student ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}

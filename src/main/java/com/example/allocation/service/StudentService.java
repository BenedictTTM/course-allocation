package com.example.allocation.service;

import com.example.allocation.dto.StudentCreateDTO;
import com.example.allocation.dto.StudentResponseDTO;
import com.example.allocation.dto.StudentUpdateDTO;
import com.example.allocation.entity.Student;
import com.example.allocation.exception.DuplicateResourceException;
import com.example.allocation.exception.ResourceNotFoundException;
import com.example.allocation.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for Student operations.
 * Implements business logic for student management.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Service
@Transactional
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * Create a new student.
     * 
     * @param dto student creation data
     * @return created student DTO
     * @throws DuplicateResourceException if student number or email already exists
     */
    public StudentResponseDTO createStudent(StudentCreateDTO dto) {
        logger.info("Creating student with number: {}", dto.getStudentNumber());

        // Check for duplicates
        if (studentRepository.existsByStudentNumber(dto.getStudentNumber())) {
            throw new DuplicateResourceException("Student", "studentNumber", dto.getStudentNumber());
        }

        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Student", "email", dto.getEmail());
        }

        // Create student entity
        Student student = Student.builder()
                .studentNumber(dto.getStudentNumber())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .maxCredits(dto.getMaxCredits() != null ? dto.getMaxCredits() : 18)
                .build();

        Student saved = studentRepository.save(student);
        logger.info("Student created with ID: {}", saved.getId());

        return mapToResponseDTO(saved);
    }

    /**
     * Get student by ID.
     * 
     * @param id student ID
     * @return student DTO
     * @throws ResourceNotFoundException if student not found
     */
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long id) {
        logger.debug("Fetching student with ID: {}", id);
        
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        
        return mapToResponseDTO(student);
    }

    /**
     * Get all students with pagination.
     * 
     * @param pageable pagination information
     * @return page of student DTOs
     */
    @Transactional(readOnly = true)
    public Page<StudentResponseDTO> getAllStudents(Pageable pageable) {
        logger.debug("Fetching all students, page: {}", pageable.getPageNumber());
        
        return studentRepository.findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    /**
     * Update student.
     * 
     * @param id student ID
     * @param dto update data
     * @return updated student DTO
     * @throws ResourceNotFoundException if student not found
     * @throws DuplicateResourceException if email already exists for another student
     */
    public StudentResponseDTO updateStudent(Long id, StudentUpdateDTO dto) {
        logger.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        // Update fields if provided
        if (dto.getFirstName() != null) {
            student.setFirstName(dto.getFirstName());
        }

        if (dto.getLastName() != null) {
            student.setLastName(dto.getLastName());
        }

        if (dto.getEmail() != null && !dto.getEmail().equals(student.getEmail())) {
            if (studentRepository.existsByEmail(dto.getEmail())) {
                throw new DuplicateResourceException("Student", "email", dto.getEmail());
            }
            student.setEmail(dto.getEmail());
        }

        if (dto.getMaxCredits() != null) {
            student.setMaxCredits(dto.getMaxCredits());
        }

        Student updated = studentRepository.save(student);
        logger.info("Student updated with ID: {}", updated.getId());

        return mapToResponseDTO(updated);
    }

    /**
     * Delete student.
     * 
     * @param id student ID
     * @throws ResourceNotFoundException if student not found
     */
    public void deleteStudent(Long id) {
        logger.info("Deleting student with ID: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student", "id", id);
        }

        studentRepository.deleteById(id);
        logger.info("Student deleted with ID: {}", id);
    }

    /**
     * Get student entity by ID (for internal use).
     * 
     * @param id student ID
     * @return student entity
     * @throws ResourceNotFoundException if student not found
     */
    @Transactional(readOnly = true)
    public Student getStudentEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
    }

    /**
     * Map Student entity to response DTO.
     */
    private StudentResponseDTO mapToResponseDTO(Student student) {
        return StudentResponseDTO.builder()
                .id(student.getId())
                .studentNumber(student.getStudentNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .maxCredits(student.getMaxCredits())
                .totalEnrolledCredits(student.getTotalEnrolledCredits())
                .build();
    }
}

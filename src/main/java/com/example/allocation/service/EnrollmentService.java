package com.example.allocation.service;

import com.example.allocation.dto.EnrollmentCreateDTO;
import com.example.allocation.dto.EnrollmentResponseDTO;
import com.example.allocation.dto.EnrollmentStatusUpdateDTO;
import com.example.allocation.entity.Course;
import com.example.allocation.entity.Enrollment;
import com.example.allocation.entity.EnrollmentStatus;
import com.example.allocation.entity.Student;
import com.example.allocation.exception.*;
import com.example.allocation.repository.EnrollmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Enrollment operations.
 * Implements complex business logic for student course allocation.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Service
@Transactional
public class EnrollmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                           StudentService studentService,
                           CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    /**
     * Create a new enrollment (student enrolls in course).
     * Implements all business rules:
     * - Check for duplicate enrollment
     * - Verify prerequisites
     * - Check max credits limit
     * - Respect course capacity (or waitlist if full)
     * 
     * @param dto enrollment creation data
     * @return created enrollment DTO with status (ENROLLED or WAITLISTED)
     */
    public EnrollmentResponseDTO createEnrollment(EnrollmentCreateDTO dto) {
        logger.info("Creating enrollment for student {} in course {}", dto.getStudentId(), dto.getCourseId());

        // Fetch student and course
        Student student = studentService.getStudentEntityById(dto.getStudentId());
        Course course = courseService.getCourseEntityById(dto.getCourseId());

        // Business rule 1: Check for duplicate enrollment
        if (enrollmentRepository.existsByStudentIdAndCourseId(dto.getStudentId(), dto.getCourseId())) {
            throw new DuplicateEnrollmentException(student.getStudentNumber(), course.getCode());
        }

        // Business rule 2: Check prerequisites
        if (!course.hasMetPrerequisites(student)) {
            String prereqCodes = course.getPrerequisites().stream()
                    .map(Course::getCode)
                    .collect(Collectors.joining(", "));
            throw new PrerequisiteNotMetException(
                String.format("Course %s requires prerequisites: %s", course.getCode(), prereqCodes)
            );
        }

        // Business rule 3: Check max credits (only if enrolling, not waitlisting)
        if (!student.canEnrollInCredits(course.getCredits())) {
            throw new MaxCreditsExceededException(
                student.getTotalEnrolledCredits(),
                student.getMaxCredits(),
                course.getCredits()
            );
        }

        // Business rule 4: Determine enrollment status based on capacity
        EnrollmentStatus status;
        if (course.hasAvailableCapacity()) {
            status = EnrollmentStatus.ENROLLED;
            logger.info("Student {} enrolled in course {} (seat available)", 
                student.getStudentNumber(), course.getCode());
        } else {
            status = EnrollmentStatus.WAITLISTED;
            logger.info("Student {} waitlisted for course {} (course full)", 
                student.getStudentNumber(), course.getCode());
        }

        // Create enrollment
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(status)
                .build();

        Enrollment saved = enrollmentRepository.save(enrollment);
        logger.info("Enrollment created with ID: {}, status: {}", saved.getId(), status);

        return mapToResponseDTO(saved);
    }

    /**
     * Get enrollment by ID.
     * 
     * @param id enrollment ID
     * @return enrollment DTO
     */
    @Transactional(readOnly = true)
    public EnrollmentResponseDTO getEnrollmentById(Long id) {
        logger.debug("Fetching enrollment with ID: {}", id);
        
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));
        
        return mapToResponseDTO(enrollment);
    }

    /**
     * Get all enrollments with optional filtering.
     * 
     * @param studentId optional student ID filter
     * @param courseId optional course ID filter
     * @param status optional status filter
     * @param pageable pagination information
     * @return page of enrollment DTOs
     */
    @Transactional(readOnly = true)
    public Page<EnrollmentResponseDTO> getAllEnrollments(Long studentId, Long courseId, 
                                                         EnrollmentStatus status, Pageable pageable) {
        logger.debug("Fetching enrollments with filters - student: {}, course: {}, status: {}", 
            studentId, courseId, status);
        
        return enrollmentRepository.findWithFilters(studentId, courseId, status, pageable)
                .map(this::mapToResponseDTO);
    }

    /**
     * Get all courses for a student.
     * 
     * @param studentId student ID
     * @return list of enrollment DTOs
     */
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getStudentCourses(Long studentId) {
        logger.debug("Fetching courses for student: {}", studentId);
        
        // Verify student exists
        studentService.getStudentEntityById(studentId);
        
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all students for a course.
     * 
     * @param courseId course ID
     * @return list of enrollment DTOs
     */
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getCourseStudents(Long courseId) {
        logger.debug("Fetching students for course: {}", courseId);
        
        // Verify course exists
        courseService.getCourseEntityById(courseId);
        
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update enrollment status.
     * Used for admin actions like promoting waitlisted students.
     * 
     * @param id enrollment ID
     * @param dto status update data
     * @return updated enrollment DTO
     */
    public EnrollmentResponseDTO updateEnrollmentStatus(Long id, EnrollmentStatusUpdateDTO dto) {
        logger.info("Updating enrollment status for ID: {} to {}", id, dto.getStatus());

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));

        EnrollmentStatus oldStatus = enrollment.getStatus();
        enrollment.setStatus(dto.getStatus());

        Enrollment updated = enrollmentRepository.save(enrollment);
        logger.info("Enrollment {} status changed from {} to {}", 
            id, oldStatus, dto.getStatus());

        return mapToResponseDTO(updated);
    }

    /**
     * Delete enrollment (drop course).
     * Automatically promotes the first waitlisted student if a seat becomes available.
     * 
     * @param id enrollment ID
     */
    public void deleteEnrollment(Long id) {
        logger.info("Deleting enrollment with ID: {}", id);

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));

        Course course = enrollment.getCourse();
        boolean wasEnrolled = enrollment.isEnrolled();

        // Delete the enrollment
        enrollmentRepository.delete(enrollment);
        logger.info("Enrollment {} deleted for student {} from course {}", 
            id, enrollment.getStudent().getStudentNumber(), course.getCode());

        // If student was enrolled (not waitlisted), promote first waitlisted student
        if (wasEnrolled) {
            promoteFirstWaitlistedStudent(course.getId());
        }
    }

    /**
     * Promote the first waitlisted student to enrolled status for a course.
     * This is called automatically when a seat becomes available.
     * 
     * @param courseId course ID
     */
    private void promoteFirstWaitlistedStudent(Long courseId) {
        logger.info("Attempting to promote waitlisted student for course {}", courseId);

        Course course = courseService.getCourseEntityById(courseId);

        // Check if there's available capacity
        if (!course.hasAvailableCapacity()) {
            logger.info("No available capacity for course {}", course.getCode());
            return;
        }

        // Find first waitlisted enrollment
        enrollmentRepository.findFirstWaitlistedByCourseId(courseId).ifPresent(waitlisted -> {
            Student student = waitlisted.getStudent();
            
            // Check if student can still enroll (credits limit)
            if (student.canEnrollInCredits(course.getCredits())) {
                waitlisted.setStatus(EnrollmentStatus.ENROLLED);
                enrollmentRepository.save(waitlisted);
                
                logger.info("Promoted student {} from waitlist to enrolled in course {}", 
                    student.getStudentNumber(), course.getCode());
            } else {
                logger.warn("Cannot promote student {} from waitlist - would exceed max credits", 
                    student.getStudentNumber());
            }
        });
    }

    /**
     * Map Enrollment entity to response DTO.
     */
    private EnrollmentResponseDTO mapToResponseDTO(Enrollment enrollment) {
        Student student = enrollment.getStudent();
        Course course = enrollment.getCourse();

        return EnrollmentResponseDTO.builder()
                .id(enrollment.getId())
                .studentId(student.getId())
                .studentNumber(student.getStudentNumber())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .courseId(course.getId())
                .courseCode(course.getCode())
                .courseTitle(course.getTitle())
                .courseCredits(course.getCredits())
                .status(enrollment.getStatus())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }
}

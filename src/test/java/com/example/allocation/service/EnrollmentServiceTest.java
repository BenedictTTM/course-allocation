package com.example.allocation.service;

import com.example.allocation.dto.EnrollmentCreateDTO;
import com.example.allocation.dto.EnrollmentResponseDTO;
import com.example.allocation.entity.*;
import com.example.allocation.exception.*;
import com.example.allocation.repository.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EnrollmentService.
 * Tests business logic for enrollment rules, capacity, waitlist, and prerequisites.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Student testStudent;
    private Course testCourse;
    private Course prerequisiteCourse;

    @BeforeEach
    void setUp() {
        // Create test student
        testStudent = Student.builder()
                .id(1L)
                .studentNumber("STU001")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@test.com")
                .maxCredits(18)
                .enrollments(new HashSet<>())
                .build();

        // Create prerequisite course
        prerequisiteCourse = Course.builder()
                .id(1L)
                .code("CS101")
                .title("Intro to CS")
                .credits(3)
                .capacity(30)
                .enrollments(new HashSet<>())
                .prerequisites(new HashSet<>())
                .build();

        // Create test course
        testCourse = Course.builder()
                .id(2L)
                .code("CS102")
                .title("Data Structures")
                .credits(4)
                .capacity(25)
                .enrollments(new HashSet<>())
                .prerequisites(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Should successfully enroll student when capacity available")
    void testSuccessfulEnrollment() {
        // Arrange
        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(1L);
            return enrollment;
        });

        // Act
        EnrollmentResponseDTO result = enrollmentService.createEnrollment(dto);

        // Assert
        assertNotNull(result);
        assertEquals(EnrollmentStatus.ENROLLED, result.getStatus());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should waitlist student when course is full")
    void testWaitlistWhenCourseFull() {
        // Arrange
        // Fill up the course to capacity
        for (int i = 0; i < 25; i++) {
            Enrollment enrollment = Enrollment.builder()
                    .student(testStudent)
                    .course(testCourse)
                    .status(EnrollmentStatus.ENROLLED)
                    .build();
            testCourse.getEnrollments().add(enrollment);
        }

        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(1L);
            return enrollment;
        });

        // Act
        EnrollmentResponseDTO result = enrollmentService.createEnrollment(dto);

        // Assert
        assertNotNull(result);
        assertEquals(EnrollmentStatus.WAITLISTED, result.getStatus());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should throw exception when student already enrolled in course")
    void testDuplicateEnrollment() {
        // Arrange
        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateEnrollmentException.class, 
            () -> enrollmentService.createEnrollment(dto));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should throw exception when max credits exceeded")
    void testMaxCreditsExceeded() {
        // Arrange
        // Enroll student in courses totaling 15 credits
        Course course1 = Course.builder().id(3L).code("MATH101").credits(5).build();
        Course course2 = Course.builder().id(4L).code("ENG101").credits(10).build();
        
        Enrollment enrollment1 = Enrollment.builder()
                .student(testStudent)
                .course(course1)
                .status(EnrollmentStatus.ENROLLED)
                .build();
        
        Enrollment enrollment2 = Enrollment.builder()
                .student(testStudent)
                .course(course2)
                .status(EnrollmentStatus.ENROLLED)
                .build();
        
        testStudent.getEnrollments().add(enrollment1);
        testStudent.getEnrollments().add(enrollment2);

        // Try to enroll in 4-credit course (total would be 19 > 18)
        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);

        // Act & Assert
        assertThrows(MaxCreditsExceededException.class, 
            () -> enrollmentService.createEnrollment(dto));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should throw exception when prerequisites not met")
    void testPrerequisitesNotMet() {
        // Arrange
        testCourse.getPrerequisites().add(prerequisiteCourse);

        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);

        // Act & Assert
        assertThrows(PrerequisiteNotMetException.class, 
            () -> enrollmentService.createEnrollment(dto));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should successfully enroll when prerequisites are met")
    void testEnrollmentWithPrerequisitesMet() {
        // Arrange
        testCourse.getPrerequisites().add(prerequisiteCourse);
        
        // Student has completed the prerequisite
        Enrollment prereqEnrollment = Enrollment.builder()
                .student(testStudent)
                .course(prerequisiteCourse)
                .status(EnrollmentStatus.ENROLLED)
                .build();
        testStudent.getEnrollments().add(prereqEnrollment);

        EnrollmentCreateDTO dto = EnrollmentCreateDTO.builder()
                .studentId(1L)
                .courseId(2L)
                .build();

        when(studentService.getStudentEntityById(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(1L);
            return enrollment;
        });

        // Act
        EnrollmentResponseDTO result = enrollmentService.createEnrollment(dto);

        // Assert
        assertNotNull(result);
        assertEquals(EnrollmentStatus.ENROLLED, result.getStatus());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Should promote waitlisted student when enrollment dropped")
    void testPromoteWaitlistedStudent() {
        // Arrange
        // Create an enrolled enrollment to delete
        Enrollment enrolledEnrollment = Enrollment.builder()
                .id(1L)
                .student(testStudent)
                .course(testCourse)
                .status(EnrollmentStatus.ENROLLED)
                .build();

        // Create a waitlisted student
        Student waitlistedStudent = Student.builder()
                .id(2L)
                .studentNumber("STU002")
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@test.com")
                .maxCredits(18)
                .enrollments(new HashSet<>())
                .build();

        Enrollment waitlistedEnrollment = Enrollment.builder()
                .id(2L)
                .student(waitlistedStudent)
                .course(testCourse)
                .status(EnrollmentStatus.WAITLISTED)
                .build();

        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrolledEnrollment));
        when(courseService.getCourseEntityById(2L)).thenReturn(testCourse);
        when(enrollmentRepository.findFirstWaitlistedByCourseId(2L))
                .thenReturn(Optional.of(waitlistedEnrollment));

        // Act
        enrollmentService.deleteEnrollment(1L);

        // Assert
        verify(enrollmentRepository).delete(enrolledEnrollment);
        verify(enrollmentRepository).save(waitlistedEnrollment);
        assertEquals(EnrollmentStatus.ENROLLED, waitlistedEnrollment.getStatus());
    }
}

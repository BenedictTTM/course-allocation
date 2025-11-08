package com.example.allocation.repository;

import com.example.allocation.entity.Enrollment;
import com.example.allocation.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Enrollment entity.
 * Provides CRUD operations and custom queries.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /**
     * Find enrollment by student ID and course ID.
     * 
     * @param studentId the student ID
     * @param courseId the course ID
     * @return Optional containing the enrollment if found
     */
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.course.id = :courseId")
    Optional<Enrollment> findByStudentIdAndCourseId(@Param("studentId") Long studentId, 
                                                      @Param("courseId") Long courseId);

    /**
     * Find all enrollments for a student.
     * 
     * @param studentId the student ID
     * @return list of enrollments
     */
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId")
    List<Enrollment> findByStudentId(@Param("studentId") Long studentId);

    /**
     * Find all enrollments for a course.
     * 
     * @param courseId the course ID
     * @return list of enrollments
     */
    @Query("SELECT e FROM Enrollment e WHERE e.course.id = :courseId")
    List<Enrollment> findByCourseId(@Param("courseId") Long courseId);

    /**
     * Find enrollments by student ID and status.
     * 
     * @param studentId the student ID
     * @param status the enrollment status
     * @return list of enrollments
     */
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status = :status")
    List<Enrollment> findByStudentIdAndStatus(@Param("studentId") Long studentId, 
                                                @Param("status") EnrollmentStatus status);

    /**
     * Find enrollments by course ID and status.
     * 
     * @param courseId the course ID
     * @param status the enrollment status
     * @return list of enrollments
     */
    @Query("SELECT e FROM Enrollment e WHERE e.course.id = :courseId AND e.status = :status ORDER BY e.createdAt ASC")
    List<Enrollment> findByCourseIdAndStatus(@Param("courseId") Long courseId, 
                                               @Param("status") EnrollmentStatus status);

    /**
     * Find all enrollments with optional filtering.
     * 
     * @param studentId optional student ID filter
     * @param courseId optional course ID filter
     * @param status optional status filter
     * @param pageable pagination information
     * @return page of enrollments
     */
    @Query("SELECT e FROM Enrollment e WHERE " +
           "(:studentId IS NULL OR e.student.id = :studentId) AND " +
           "(:courseId IS NULL OR e.course.id = :courseId) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Enrollment> findWithFilters(@Param("studentId") Long studentId,
                                      @Param("courseId") Long courseId,
                                      @Param("status") EnrollmentStatus status,
                                      Pageable pageable);

    /**
     * Check if an enrollment exists for student and course.
     * 
     * @param studentId the student ID
     * @param courseId the course ID
     * @return true if exists
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Enrollment e " +
           "WHERE e.student.id = :studentId AND e.course.id = :courseId")
    boolean existsByStudentIdAndCourseId(@Param("studentId") Long studentId, 
                                          @Param("courseId") Long courseId);

    /**
     * Get the first waitlisted enrollment for a course (by creation time).
     * 
     * @param courseId the course ID
     * @return Optional containing the first waitlisted enrollment
     */
    @Query("SELECT e FROM Enrollment e WHERE e.course.id = :courseId AND e.status = 'WAITLISTED' " +
           "ORDER BY e.createdAt ASC")
    Optional<Enrollment> findFirstWaitlistedByCourseId(@Param("courseId") Long courseId);
}

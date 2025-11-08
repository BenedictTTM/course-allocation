package com.example.allocation.repository;

import com.example.allocation.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Student entity.
 * Provides CRUD operations and custom queries.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Find a student by student number.
     * 
     * @param studentNumber the student number
     * @return Optional containing the student if found
     */
    Optional<Student> findByStudentNumber(String studentNumber);

    /**
     * Find a student by email.
     * 
     * @param email the email address
     * @return Optional containing the student if found
     */
    Optional<Student> findByEmail(String email);

    /**
     * Check if a student exists with the given student number.
     * 
     * @param studentNumber the student number to check
     * @return true if exists
     */
    boolean existsByStudentNumber(String studentNumber);

    /**
     * Check if a student exists with the given email.
     * 
     * @param email the email to check
     * @return true if exists
     */
    boolean existsByEmail(String email);

    /**
     * Find all students with pagination.
     * 
     * @param pageable pagination information
     * @return page of students
     */
    Page<Student> findAll(Pageable pageable);
}

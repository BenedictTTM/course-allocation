package com.example.allocation.repository;

import com.example.allocation.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Course entity.
 * Provides CRUD operations and custom queries.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * Find a course by course code.
     * 
     * @param code the course code
     * @return Optional containing the course if found
     */
    Optional<Course> findByCode(String code);

    /**
     * Check if a course exists with the given code.
     * 
     * @param code the course code to check
     * @return true if exists
     */
    boolean existsByCode(String code);

    /**
     * Find courses by title containing the search term (case-insensitive).
     * 
     * @param title search term
     * @param pageable pagination information
     * @return page of matching courses
     */
    Page<Course> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /**
     * Find courses by code containing the search term (case-insensitive).
     * 
     * @param code search term
     * @param pageable pagination information
     * @return page of matching courses
     */
    Page<Course> findByCodeContainingIgnoreCase(String code, Pageable pageable);

    /**
     * Search courses by code or title containing the search term.
     * 
     * @param code search term for code
     * @param title search term for title
     * @param pageable pagination information
     * @return page of matching courses
     */
    @Query("SELECT c FROM Course c WHERE LOWER(c.code) LIKE LOWER(CONCAT('%', :code, '%')) " +
           "OR LOWER(c.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    Page<Course> searchByCodeOrTitle(@Param("code") String code, 
                                      @Param("title") String title, 
                                      Pageable pageable);

    /**
     * Find all courses with pagination.
     * 
     * @param pageable pagination information
     * @return page of courses
     */
    Page<Course> findAll(Pageable pageable);
}

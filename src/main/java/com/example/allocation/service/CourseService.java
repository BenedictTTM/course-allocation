package com.example.allocation.service;

import com.example.allocation.dto.CourseCreateDTO;
import com.example.allocation.dto.CourseResponseDTO;
import com.example.allocation.dto.CourseUpdateDTO;
import com.example.allocation.entity.Course;
import com.example.allocation.exception.DuplicateResourceException;
import com.example.allocation.exception.ResourceNotFoundException;
import com.example.allocation.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for Course operations.
 * Implements business logic for course management.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
@Service
@Transactional
public class CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    /**
     * Create a new course.
     * 
     * @param dto course creation data
     * @return created course DTO
     * @throws DuplicateResourceException if course code already exists
     */
    public CourseResponseDTO createCourse(CourseCreateDTO dto) {
        logger.info("Creating course with code: {}", dto.getCode());

        // Check for duplicate course code
        if (courseRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Course", "code", dto.getCode());
        }

        // Fetch prerequisites if provided
        Set<Course> prerequisites = new HashSet<>();
        if (dto.getPrerequisiteIds() != null && !dto.getPrerequisiteIds().isEmpty()) {
            for (Long prereqId : dto.getPrerequisiteIds()) {
                Course prereq = courseRepository.findById(prereqId)
                        .orElseThrow(() -> new ResourceNotFoundException("Course", "id", prereqId));
                prerequisites.add(prereq);
            }
        }

        // Create course entity
        Course course = Course.builder()
                .code(dto.getCode())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .credits(dto.getCredits())
                .capacity(dto.getCapacity())
                .schedule(dto.getSchedule())
                .prerequisites(prerequisites)
                .build();

        Course saved = courseRepository.save(course);
        logger.info("Course created with ID: {}", saved.getId());

        return mapToResponseDTO(saved);
    }

    /**
     * Get course by ID.
     * 
     * @param id course ID
     * @return course DTO
     * @throws ResourceNotFoundException if course not found
     */
    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseById(Long id) {
        logger.debug("Fetching course with ID: {}", id);
        
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
        
        return mapToResponseDTO(course);
    }

    /**
     * Get all courses with pagination and optional filtering.
     * 
     * @param code optional code filter
     * @param title optional title filter
     * @param pageable pagination information
     * @return page of course DTOs
     */
    @Transactional(readOnly = true)
    public Page<CourseResponseDTO> getAllCourses(String code, String title, Pageable pageable) {
        logger.debug("Fetching courses, page: {}", pageable.getPageNumber());
        
        Page<Course> courses;
        
        if (code != null && !code.isEmpty()) {
            courses = courseRepository.findByCodeContainingIgnoreCase(code, pageable);
        } else if (title != null && !title.isEmpty()) {
            courses = courseRepository.findByTitleContainingIgnoreCase(title, pageable);
        } else {
            courses = courseRepository.findAll(pageable);
        }
        
        return courses.map(this::mapToResponseDTO);
    }

    /**
     * Update course.
     * 
     * @param id course ID
     * @param dto update data
     * @return updated course DTO
     * @throws ResourceNotFoundException if course not found
     */
    public CourseResponseDTO updateCourse(Long id, CourseUpdateDTO dto) {
        logger.info("Updating course with ID: {}", id);

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));

        // Update fields if provided
        if (dto.getTitle() != null) {
            course.setTitle(dto.getTitle());
        }

        if (dto.getDescription() != null) {
            course.setDescription(dto.getDescription());
        }

        if (dto.getCredits() != null) {
            course.setCredits(dto.getCredits());
        }

        if (dto.getCapacity() != null) {
            course.setCapacity(dto.getCapacity());
        }

        if (dto.getSchedule() != null) {
            course.setSchedule(dto.getSchedule());
        }

        // Update prerequisites if provided
        if (dto.getPrerequisiteIds() != null) {
            Set<Course> prerequisites = new HashSet<>();
            for (Long prereqId : dto.getPrerequisiteIds()) {
                Course prereq = courseRepository.findById(prereqId)
                        .orElseThrow(() -> new ResourceNotFoundException("Course", "id", prereqId));
                prerequisites.add(prereq);
            }
            course.setPrerequisites(prerequisites);
        }

        Course updated = courseRepository.save(course);
        logger.info("Course updated with ID: {}", updated.getId());

        return mapToResponseDTO(updated);
    }

    /**
     * Delete course.
     * 
     * @param id course ID
     * @throws ResourceNotFoundException if course not found
     */
    public void deleteCourse(Long id) {
        logger.info("Deleting course with ID: {}", id);

        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course", "id", id);
        }

        courseRepository.deleteById(id);
        logger.info("Course deleted with ID: {}", id);
    }

    /**
     * Get course entity by ID (for internal use).
     * 
     * @param id course ID
     * @return course entity
     * @throws ResourceNotFoundException if course not found
     */
    @Transactional(readOnly = true)
    public Course getCourseEntityById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
    }

    /**
     * Map Course entity to response DTO.
     */
    private CourseResponseDTO mapToResponseDTO(Course course) {
        Set<String> prerequisiteCodes = course.getPrerequisites() != null 
            ? course.getPrerequisites().stream()
                .map(Course::getCode)
                .collect(Collectors.toSet())
            : new HashSet<>();

        return CourseResponseDTO.builder()
                .id(course.getId())
                .code(course.getCode())
                .title(course.getTitle())
                .description(course.getDescription())
                .credits(course.getCredits())
                .capacity(course.getCapacity())
                .schedule(course.getSchedule())
                .enrolledCount(course.getEnrolledCount())
                .waitlistCount(course.getWaitlistCount())
                .prerequisiteCodes(prerequisiteCodes)
                .build();
    }
}

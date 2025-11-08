package com.example.allocation.entity;

/**
 * Enum representing the status of a student's enrollment in a course.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
public enum EnrollmentStatus {
    /**
     * Student has requested enrollment but not yet confirmed.
     */
    REQUESTED,
    
    /**
     * Student is actively enrolled in the course.
     */
    ENROLLED,
    
    /**
     * Course is full; student is on the waitlist.
     */
    WAITLISTED,
    
    /**
     * Student has dropped the course.
     */
    DROPPED
}

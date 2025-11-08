package com.example.allocation.exception;

/**
 * Exception thrown when attempting to create a duplicate enrollment.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
public class DuplicateEnrollmentException extends RuntimeException {

    public DuplicateEnrollmentException(String message) {
        super(message);
    }

    public DuplicateEnrollmentException(String studentNumber, String courseCode) {
        super(String.format("Student %s is already enrolled in course %s", studentNumber, courseCode));
    }
}

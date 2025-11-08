package com.example.allocation.exception;

/**
 * Exception thrown when a student does not meet course prerequisites.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
public class PrerequisiteNotMetException extends RuntimeException {

    public PrerequisiteNotMetException(String message) {
        super(message);
    }

    public PrerequisiteNotMetException(String courseCode) {
        super(String.format("Prerequisites for course %s have not been met", courseCode));
    }
}

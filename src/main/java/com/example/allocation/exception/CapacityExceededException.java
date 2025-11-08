package com.example.allocation.exception;

/**
 * Exception thrown when a course has reached its capacity.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
public class CapacityExceededException extends RuntimeException {

    public CapacityExceededException(String message) {
        super(message);
    }

    public CapacityExceededException(String courseCode, long enrolledCount, int capacity) {
        super(String.format("Course %s has reached capacity (%d/%d enrolled)", 
              courseCode, enrolledCount, capacity));
    }
}

package com.example.allocation.exception;

/**
 * Exception thrown when a student attempts to enroll in more credits than allowed.
 * 
 * @author Course Allocation Team
 * @version 1.0.0
 */
public class MaxCreditsExceededException extends RuntimeException {

    public MaxCreditsExceededException(String message) {
        super(message);
    }

    public MaxCreditsExceededException(int currentCredits, int maxCredits, int additionalCredits) {
        super(String.format("Cannot enroll: Current enrolled credits (%d) + course credits (%d) would exceed maximum allowed credits (%d)", 
              currentCredits, additionalCredits, maxCredits));
    }
}

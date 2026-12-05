package com.gradegoal.util;

/**
 * Thrown when a user-entered value is invalid (out of range, not a number, empty name ...).
 * The message is always written so that it can be shown directly to the user.
 */
public class ValidationException extends IllegalArgumentException {

    public ValidationException(String message) {
        super(message);
    }
}

package com.gradegoal.util;

import java.util.regex.Pattern;

/**
 * Central place for all input validation rules.
 * Every method either returns a clean value or throws a {@link ValidationException}
 * whose message can be shown to the user as-is.
 */
public final class InputValidator {

    public static final double CIE_MAX = 30;
    public static final double INTERNAL_MAX = 20;
    public static final double SEE_MAX = 50;
    public static final double FINAL_TOTAL_MAX = 100;
    public static final double SGPA_MAX = 10;
    public static final double CREDITS_MAX = 30;
    public static final int SUBJECT_NAME_MAX_LENGTH = 60;

    /** Up to 3 digits, optionally followed by up to 2 decimal places. No signs, letters or spaces. */
    private static final Pattern NUMBER = Pattern.compile("\\d{1,3}(\\.\\d{1,2})?");

    private InputValidator() {
    }

    /**
     * Parses an optional number. An empty field means "not entered yet" and returns null —
     * it is never treated as zero.
     */
    public static Double parseOptionalNumber(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String trimmed = text.trim();
        if (!NUMBER.matcher(trimmed).matches()) {
            throw new ValidationException(fieldName
                    + " must be a number (digits only, up to 2 decimal places).");
        }
        return Double.valueOf(trimmed);
    }

    /** Parses an optional mark and checks it lies between 0 and the given maximum. */
    public static Double parseMark(String text, double maximum, String fieldName) {
        return checkRange(parseOptionalNumber(text, fieldName), 0, maximum, fieldName);
    }

    /** Parses credits, which are mandatory and must be positive. */
    public static double parseCredits(String text) {
        Double value = parseOptionalNumber(text, "Credits");
        if (value == null) {
            throw new ValidationException("Credits are required.");
        }
        return requireCredits(value);
    }

    /** Parses the desired SGPA (optional, 0 – 10). */
    public static Double parseSgpa(String text, String fieldName) {
        return checkRange(parseOptionalNumber(text, fieldName), 0, SGPA_MAX, fieldName);
    }

    /** Credits must be greater than zero (and sensibly bounded). */
    public static double requireCredits(double credits) {
        if (Double.isNaN(credits) || credits <= 0 || credits > CREDITS_MAX) {
            throw new ValidationException("Credits must be greater than 0 and at most "
                    + DisplayFormat.marks(CREDITS_MAX) + ".");
        }
        return credits;
    }

    /** Range check that allows null (null = not entered). */
    public static Double checkRange(Double value, double min, double max, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isNaN() || value.isInfinite() || value < min || value > max) {
            throw new ValidationException(fieldName + " must be between "
                    + DisplayFormat.marks(min) + " and " + DisplayFormat.marks(max) + ".");
        }
        return value;
    }

    /** Subject names cannot be empty. */
    public static String requireSubjectName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Subject name cannot be empty.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > SUBJECT_NAME_MAX_LENGTH) {
            throw new ValidationException("Subject name can be at most "
                    + SUBJECT_NAME_MAX_LENGTH + " characters long.");
        }
        return trimmed;
    }
}

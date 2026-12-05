package com.gradegoal.model;

/**
 * The fixed grading scale used throughout the application.
 *
 * IMPORTANT: a grade is always decided from the ROUNDED final total (out of 100).
 * The actual (unrounded) total is first rounded to the nearest whole number using
 * Math.round(), so 89.5 becomes 90 (grade O) and 49.5 becomes 50 (grade C).
 */
public enum Grade {

    O("O", 90, 10),
    A_PLUS("A+", 80, 9),
    A("A", 70, 8),
    B_PLUS("B+", 60, 7),
    B("B", 55, 6),
    C("C", 50, 5),
    F("F", 0, 0);

    private final String label;
    private final int minimumRoundedMarks;
    private final int gradePoint;

    Grade(String label, int minimumRoundedMarks, int gradePoint) {
        this.label = label;
        this.minimumRoundedMarks = minimumRoundedMarks;
        this.gradePoint = gradePoint;
    }

    public String getLabel() {
        return label;
    }

    public int getGradePoint() {
        return gradePoint;
    }

    public int getMinimumRoundedMarks() {
        return minimumRoundedMarks;
    }

    /** Highest rounded total that still receives this grade (e.g. 89 for A+). */
    public int getMaximumRoundedMarks() {
        Grade higher = higherGrade();
        return higher == null ? 100 : higher.minimumRoundedMarks - 1;
    }

    /**
     * The smallest UNROUNDED final total that still rounds into this grade.
     * For O this is 89.5, because Math.round(89.5) = 90.
     */
    public double getMinimumActualTotal() {
        return minimumRoundedMarks == 0 ? 0.0 : minimumRoundedMarks - 0.5;
    }

    /** The next better grade, or null for O. */
    public Grade higherGrade() {
        int index = ordinal();
        return index == 0 ? null : values()[index - 1];
    }

    /** "O – 10 grade points" (used in drop-downs). */
    public String getDisplayName() {
        return label + "  –  " + gradePoint + " grade point" + (gradePoint == 1 ? "" : "s");
    }

    /** "90–100" (used in the grading scale table). */
    public String getRangeText() {
        return minimumRoundedMarks == 0 ? "Below 50" : minimumRoundedMarks + "–" + getMaximumRoundedMarks();
    }

    /**
     * Rounds an actual final total to the nearest whole number.
     * Values ending in .5 or more round up, values below .5 round down (Math.round).
     */
    public static int roundFinalTotal(double actualTotal) {
        if (Double.isNaN(actualTotal) || actualTotal < 0 || actualTotal > 100) {
            throw new IllegalArgumentException("Final total must be between 0 and 100, got " + actualTotal);
        }
        return (int) Math.round(actualTotal);
    }

    /** Looks up the grade for a rounded total (0 – 100). */
    public static Grade fromRoundedMarks(int roundedMarks) {
        if (roundedMarks < 0 || roundedMarks > 100) {
            throw new IllegalArgumentException("Rounded total must be between 0 and 100, got " + roundedMarks);
        }
        for (Grade grade : values()) {
            if (roundedMarks >= grade.minimumRoundedMarks) {
                return grade;
            }
        }
        return F;
    }

    /** Rounds first, then grades. Never grades the unrounded value directly. */
    public static Grade fromActualTotal(double actualTotal) {
        return fromRoundedMarks(roundFinalTotal(actualTotal));
    }

    @Override
    public String toString() {
        return label;
    }
}

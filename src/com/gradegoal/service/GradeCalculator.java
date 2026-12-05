package com.gradegoal.service;

import com.gradegoal.model.Grade;
import com.gradegoal.model.Subject;
import com.gradegoal.util.MarkMath;

/**
 * Subject-level mark calculations.
 *
 *   CIE Average        = (CIE 1 + CIE 2) / 2                      (out of 30)
 *   Actual Final Total = CIE Average + Internal Marks + SEE       (out of 100)
 *   Rounded Final      = Math.round(Actual Final Total)
 *   Grade / GP         = looked up from the ROUNDED final total
 *
 * Every method returns null when a needed mark has not been entered, instead of
 * pretending the missing mark is zero.
 */
public final class GradeCalculator {

    private GradeCalculator() {
    }

    /** (CIE 1 + CIE 2) / 2, or null if either CIE mark is missing. */
    public static Double cieAverage(Subject subject) {
        if (subject.getCie1() == null || subject.getCie2() == null) {
            return null;
        }
        return MarkMath.average(subject.getCie1(), subject.getCie2());
    }

    /** CIE average + internal marks: what the student has secured before the SEE (out of 50). */
    public static Double securedMarks(Subject subject) {
        Double cieAverage = cieAverage(subject);
        if (cieAverage == null || subject.getInternalMarks() == null) {
            return null;
        }
        return MarkMath.add(cieAverage, subject.getInternalMarks());
    }

    /**
     * Actual final total (with decimals). Only the CIE AVERAGE is added —
     * CIE 1 and CIE 2 are never added separately.
     */
    public static Double actualFinalTotal(Subject subject) {
        Double secured = securedMarks(subject);
        if (secured == null || subject.getExpectedSee() == null) {
            return null;
        }
        return MarkMath.add(secured, subject.getExpectedSee());
    }

    /** Actual final total rounded to the nearest whole number (separate value; actual is kept). */
    public static Integer roundedFinalTotal(Subject subject) {
        Double actual = actualFinalTotal(subject);
        return actual == null ? null : Grade.roundFinalTotal(actual);
    }

    /** Letter grade based on the rounded final total. */
    public static Grade grade(Subject subject) {
        Integer rounded = roundedFinalTotal(subject);
        return rounded == null ? null : Grade.fromRoundedMarks(rounded);
    }

    /** Grade point based on the rounded final total. */
    public static Integer gradePoint(Subject subject) {
        Grade grade = grade(subject);
        return grade == null ? null : grade.getGradePoint();
    }

    /**
     * SEE marks needed to reach a grade, given the marks already secured.
     * Uses the lowest actual total that rounds into the grade (e.g. 89.5 for O).
     * The result can be zero/negative (already secured) or above 50 (not achievable).
     */
    public static double requiredSeeForGrade(double securedMarks, Grade grade) {
        return MarkMath.subtract(grade.getMinimumActualTotal(), securedMarks);
    }
}

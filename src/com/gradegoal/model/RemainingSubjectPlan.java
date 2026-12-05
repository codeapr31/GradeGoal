package com.gradegoal.model;

import com.gradegoal.util.MarkMath;

/**
 * Recommended target for one subject whose SEE exam is still remaining
 * (one row of the Desired SGPA Planner breakdown table).
 */
public class RemainingSubjectPlan {

    private final Subject subject;
    private final double cieAverage;
    private final double internalMarks;
    private final Grade recommendedGrade;
    private final double requiredSee;
    private final Grade lowestPossibleGrade;
    private final Grade highestPossibleGrade;

    public RemainingSubjectPlan(Subject subject, double cieAverage, double internalMarks,
                                Grade recommendedGrade, double requiredSee,
                                Grade lowestPossibleGrade, Grade highestPossibleGrade) {
        this.subject = subject;
        this.cieAverage = cieAverage;
        this.internalMarks = internalMarks;
        this.recommendedGrade = recommendedGrade;
        this.requiredSee = requiredSee;
        this.lowestPossibleGrade = lowestPossibleGrade;
        this.highestPossibleGrade = highestPossibleGrade;
    }

    public Subject getSubject() {
        return subject;
    }

    public String getSubjectName() {
        return subject.getName();
    }

    public double getCredits() {
        return subject.getCredits();
    }

    public double getCieAverage() {
        return cieAverage;
    }

    public double getInternalMarks() {
        return internalMarks;
    }

    /** Grade the student should aim for in this subject. */
    public Grade getRecommendedGrade() {
        return recommendedGrade;
    }

    /** Minimum SEE marks (out of 50) needed for the recommended grade. */
    public double getRequiredSee() {
        return requiredSee;
    }

    /** Final total if the student scores exactly the required SEE. */
    public double getResultingActualTotal() {
        return MarkMath.add(cieAverage, internalMarks, requiredSee);
    }

    /** Grade the student gets even with 0 in SEE. */
    public Grade getLowestPossibleGrade() {
        return lowestPossibleGrade;
    }

    /** Grade the student gets with 50 in SEE. */
    public Grade getHighestPossibleGrade() {
        return highestPossibleGrade;
    }
}

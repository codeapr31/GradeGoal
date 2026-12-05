package com.gradegoal.model;

import java.util.List;

/**
 * Result of the Semester SGPA calculation.
 * The SGPA is null whenever any subject is incomplete, so a misleading SGPA is never shown.
 */
public class SemesterSummary {

    private final int totalSubjects;
    private final double totalCredits;
    private final double creditPoints;
    private final Double sgpa;
    private final List<String> issues;

    public SemesterSummary(int totalSubjects, double totalCredits, double creditPoints,
                           Double sgpa, List<String> issues) {
        this.totalSubjects = totalSubjects;
        this.totalCredits = totalCredits;
        this.creditPoints = creditPoints;
        this.sgpa = sgpa;
        this.issues = List.copyOf(issues);
    }

    public int getTotalSubjects() {
        return totalSubjects;
    }

    public double getTotalCredits() {
        return totalCredits;
    }

    /** Σ(credits × grade points) of the subjects that have complete marks. */
    public double getCreditPoints() {
        return creditPoints;
    }

    /** Semester SGPA, or null if it cannot be calculated reliably yet. */
    public Double getSgpa() {
        return sgpa;
    }

    /** Reasons why the SGPA could not be calculated (empty when it was). */
    public List<String> getIssues() {
        return issues;
    }

    public boolean isComplete() {
        return sgpa != null;
    }
}

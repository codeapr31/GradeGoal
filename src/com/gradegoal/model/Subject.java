package com.gradegoal.model;

import com.gradegoal.util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * One subject of the semester.
 *
 * Encapsulation: every field is private and every setter validates its value, so a
 * Subject can never hold out-of-range marks. Marks are stored as Double so that a mark
 * which has not been entered yet is null — it is never silently treated as zero.
 *
 * Internal marks are ALWAYS entered by the user. Nothing in this class (or anywhere else)
 * derives them from CIE marks, and changing CIE marks never touches them.
 */
public class Subject {

    private String name;
    private double credits;
    private Double cie1;
    private Double cie2;
    private Double internalMarks;
    private Double expectedSee;
    private boolean seeCompleted;

    public Subject(String name, double credits) {
        setName(name);
        setCredits(credits);
    }

    public Subject(String name, double credits, Double cie1, Double cie2,
                   Double internalMarks, Double expectedSee) {
        this(name, credits);
        setCie1(cie1);
        setCie2(cie2);
        setInternalMarks(internalMarks);
        setExpectedSee(expectedSee);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireSubjectName(name);
    }

    public double getCredits() {
        return credits;
    }

    public void setCredits(double credits) {
        this.credits = InputValidator.requireCredits(credits);
    }

    public Double getCie1() {
        return cie1;
    }

    public void setCie1(Double cie1) {
        this.cie1 = InputValidator.checkRange(cie1, 0, InputValidator.CIE_MAX, "CIE 1");
    }

    public Double getCie2() {
        return cie2;
    }

    public void setCie2(Double cie2) {
        this.cie2 = InputValidator.checkRange(cie2, 0, InputValidator.CIE_MAX, "CIE 2");
    }

    public Double getInternalMarks() {
        return internalMarks;
    }

    /** Internal marks (out of 20) exactly as typed by the user. */
    public void setInternalMarks(Double internalMarks) {
        this.internalMarks = InputValidator.checkRange(internalMarks, 0, InputValidator.INTERNAL_MAX,
                "Internal marks");
    }

    public Double getExpectedSee() {
        return expectedSee;
    }

    public void setExpectedSee(Double expectedSee) {
        this.expectedSee = InputValidator.checkRange(expectedSee, 0, InputValidator.SEE_MAX, "Expected SEE");
    }

    /** True when the SEE exam is already over, so the SEE value is the real result. */
    public boolean isSeeCompleted() {
        return seeCompleted;
    }

    public void setSeeCompleted(boolean seeCompleted) {
        this.seeCompleted = seeCompleted;
    }

    /** Names of the CIE / internal fields that are still empty. */
    public List<String> getMissingAssessmentFields() {
        List<String> missing = new ArrayList<>();
        if (cie1 == null) {
            missing.add("CIE 1");
        }
        if (cie2 == null) {
            missing.add("CIE 2");
        }
        if (internalMarks == null) {
            missing.add("Internal Marks");
        }
        return missing;
    }

    /** Names of all mark fields (including SEE) that are still empty. */
    public List<String> getMissingFields() {
        List<String> missing = getMissingAssessmentFields();
        if (expectedSee == null) {
            missing.add("Expected SEE");
        }
        return missing;
    }

    /** True when every mark needed for the final total has been entered. */
    public boolean hasAllMarks() {
        return getMissingFields().isEmpty();
    }

    @Override
    public String toString() {
        return name;
    }
}

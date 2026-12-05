package com.gradegoal.model;

import com.gradegoal.util.DisplayFormat;

import java.util.List;

/**
 * Result of the Desired SGPA Planner.
 */
public class SgpaGoalResult extends GoalResult {

    private Double currentSgpa;
    private Double desiredSgpa;
    private Double requiredAverageGradePoint;
    private Double maximumAchievableSgpa;
    private Double minimumGuaranteedSgpa;
    private Double projectedSgpa;
    private double totalCredits;
    private double completedCredits;
    private double remainingCredits;
    private int completedSubjectCount;
    private int remainingSubjectCount;
    private Grade uniformTargetGrade;
    private List<RemainingSubjectPlan> remainingPlans = List.of();

    public SgpaGoalResult(GoalStatus status, List<String> missingInformation) {
        super(status, missingInformation);
    }

    /** SGPA from the Semester SGPA Calculator (uses expected SEE marks). Null if incomplete. */
    public Double getCurrentSgpa() {
        return currentSgpa;
    }

    public void setCurrentSgpa(Double currentSgpa) {
        this.currentSgpa = currentSgpa;
    }

    public Double getDesiredSgpa() {
        return desiredSgpa;
    }

    public void setDesiredSgpa(Double desiredSgpa) {
        this.desiredSgpa = desiredSgpa;
    }

    /** Desired − current, or null if either is unknown. */
    public Double getSgpaDifference() {
        if (currentSgpa == null || desiredSgpa == null) {
            return null;
        }
        return desiredSgpa - currentSgpa;
    }

    /** Average grade point needed across the remaining subjects (credit-weighted). */
    public Double getRequiredAverageGradePoint() {
        return requiredAverageGradePoint;
    }

    public void setRequiredAverageGradePoint(Double requiredAverageGradePoint) {
        this.requiredAverageGradePoint = requiredAverageGradePoint;
    }

    /** SGPA if every remaining subject gets 50/50 in SEE. */
    public Double getMaximumAchievableSgpa() {
        return maximumAchievableSgpa;
    }

    public void setMaximumAchievableSgpa(Double maximumAchievableSgpa) {
        this.maximumAchievableSgpa = maximumAchievableSgpa;
    }

    /** SGPA if every remaining subject gets 0 in SEE. */
    public Double getMinimumGuaranteedSgpa() {
        return minimumGuaranteedSgpa;
    }

    public void setMinimumGuaranteedSgpa(Double minimumGuaranteedSgpa) {
        this.minimumGuaranteedSgpa = minimumGuaranteedSgpa;
    }

    /** SGPA reached by following the recommended plan. */
    public Double getProjectedSgpa() {
        return projectedSgpa;
    }

    public void setProjectedSgpa(Double projectedSgpa) {
        this.projectedSgpa = projectedSgpa;
    }

    public double getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(double totalCredits) {
        this.totalCredits = totalCredits;
    }

    public double getCompletedCredits() {
        return completedCredits;
    }

    public void setCompletedCredits(double completedCredits) {
        this.completedCredits = completedCredits;
    }

    public double getRemainingCredits() {
        return remainingCredits;
    }

    public void setRemainingCredits(double remainingCredits) {
        this.remainingCredits = remainingCredits;
    }

    public int getCompletedSubjectCount() {
        return completedSubjectCount;
    }

    public void setCompletedSubjectCount(int completedSubjectCount) {
        this.completedSubjectCount = completedSubjectCount;
    }

    public int getRemainingSubjectCount() {
        return remainingSubjectCount;
    }

    public void setRemainingSubjectCount(int remainingSubjectCount) {
        this.remainingSubjectCount = remainingSubjectCount;
    }

    /** Lowest single grade that, scored in every remaining subject, reaches the target (may be null). */
    public Grade getUniformTargetGrade() {
        return uniformTargetGrade;
    }

    public void setUniformTargetGrade(Grade uniformTargetGrade) {
        this.uniformTargetGrade = uniformTargetGrade;
    }

    public List<RemainingSubjectPlan> getRemainingPlans() {
        return remainingPlans;
    }

    public void setRemainingPlans(List<RemainingSubjectPlan> remainingPlans) {
        this.remainingPlans = List.copyOf(remainingPlans);
    }

    @Override
    public String getSummaryMessage() {
        String desired = DisplayFormat.sgpa(desiredSgpa);
        switch (getStatus()) {
            case MORE_INFO_REQUIRED:
                return "The planner needs a little more information before it can calculate your target accurately.";
            case ALREADY_ACHIEVED:
                return "Your completed subjects and the marks you have already secured guarantee an SGPA of at least "
                        + DisplayFormat.sgpa(minimumGuaranteedSgpa) + ", which already meets your goal of "
                        + desired + ".";
            case NOT_ACHIEVABLE:
                if (remainingSubjectCount == 0) {
                    return "All subjects are completed. Your final SGPA is "
                            + DisplayFormat.sgpa(maximumAchievableSgpa) + ", which is below your goal of "
                            + desired + ".";
                }
                return "Even with 50/50 in the SEE of every remaining subject, the maximum achievable SGPA is "
                        + DisplayFormat.sgpa(maximumAchievableSgpa) + ", which is below your goal of "
                        + desired + ".";
            case ACHIEVABLE:
            default:
                String text = "You need an average of " + DisplayFormat.sgpa(requiredAverageGradePoint)
                        + " grade points across " + remainingSubjectCount + " remaining subject"
                        + (remainingSubjectCount == 1 ? "" : "s") + " (" + DisplayFormat.marks(remainingCredits)
                        + " credits). Following the SEE targets below gives an SGPA of "
                        + DisplayFormat.sgpa(projectedSgpa) + ".";
                if (currentSgpa != null && currentSgpa >= desiredSgpa) {
                    text += " Your current expected SEE marks already meet this goal.";
                }
                return text;
        }
    }
}

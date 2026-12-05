package com.gradegoal.model;

import com.gradegoal.util.DisplayFormat;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.MarkMath;

import java.util.List;

/**
 * Result of the Subject Grade Goal Predictor: the minimum SEE marks a student needs in one
 * subject to reach a chosen grade, taking the nearest-whole-number rounding rule into account.
 */
public class SubjectGoalResult extends GoalResult {

    private final Subject subject;
    private final Grade targetGrade;
    /** CIE average + internal marks (marks secured before the SEE). Null if not available. */
    private final Double securedMarks;
    /** Minimum SEE needed. 0 when already secured; above 50 when not achievable; null when unknown. */
    private final Double requiredSee;

    public SubjectGoalResult(GoalStatus status, List<String> missingInformation, Subject subject,
                             Grade targetGrade, Double securedMarks, Double requiredSee) {
        super(status, missingInformation);
        this.subject = subject;
        this.targetGrade = targetGrade;
        this.securedMarks = securedMarks;
        this.requiredSee = requiredSee;
    }

    public Subject getSubject() {
        return subject;
    }

    public Grade getTargetGrade() {
        return targetGrade;
    }

    public Double getSecuredMarks() {
        return securedMarks;
    }

    public Double getRequiredSee() {
        return requiredSee;
    }

    /** Final total if the student scores exactly the required SEE (null when not reachable). */
    public Double getActualTotalAtRequiredSee() {
        if (!isReachable()) {
            return null;
        }
        return MarkMath.add(securedMarks, requiredSee);
    }

    public Integer getRoundedTotalAtRequiredSee() {
        Double total = getActualTotalAtRequiredSee();
        return total == null ? null : Grade.roundFinalTotal(total);
    }

    public Grade getGradeAtRequiredSee() {
        Double total = getActualTotalAtRequiredSee();
        return total == null ? null : Grade.fromActualTotal(total);
    }

    /** Final total if the student scores the full 50 in SEE. */
    public Double getMaximumPossibleTotal() {
        return securedMarks == null ? null : MarkMath.add(securedMarks, InputValidator.SEE_MAX);
    }

    public Integer getMaximumRoundedTotal() {
        Double max = getMaximumPossibleTotal();
        return max == null ? null : Grade.roundFinalTotal(max);
    }

    public Grade getMaximumAchievableGrade() {
        Double max = getMaximumPossibleTotal();
        return max == null ? null : Grade.fromActualTotal(max);
    }

    /** SEE required when SEE marks are only awarded as whole numbers. */
    public Integer getRequiredSeeWholeMarks() {
        return requiredSee == null ? null : (int) Math.ceil(requiredSee - 1e-9);
    }

    @Override
    public String getSummaryMessage() {
        String grade = targetGrade.getLabel() + " (" + targetGrade.getGradePoint() + " GP)";
        switch (getStatus()) {
            case MORE_INFO_REQUIRED:
                return "The prediction needs the CIE 1, CIE 2 and internal marks of this subject. "
                        + "Enter the missing marks in the Semester SGPA Calculator.";
            case ALREADY_ACHIEVED:
                if (targetGrade == Grade.F) {
                    return "Every result is at least grade F, so no SEE marks are needed for this target.";
                }
                return "You have already secured grade " + grade + ". CIE average + internal marks = "
                        + DisplayFormat.marks(securedMarks) + ", which rounds to "
                        + Grade.roundFinalTotal(securedMarks) + ". Any SEE score keeps you at or above "
                        + targetGrade.getLabel() + ".";
            case NOT_ACHIEVABLE:
                return "Grade " + grade + " would need " + DisplayFormat.marks(requiredSee)
                        + " marks in SEE, but SEE is out of 50. Scoring the full 50 gives a final total of "
                        + DisplayFormat.marks(getMaximumPossibleTotal()) + " (rounded "
                        + getMaximumRoundedTotal() + "), so the best grade you can reach is "
                        + getMaximumAchievableGrade().getLabel() + ".";
            case ACHIEVABLE:
            default:
                return "Score at least " + DisplayFormat.marks(requiredSee) + " / 50 in SEE to reach grade "
                        + grade + ". That gives a final total of "
                        + DisplayFormat.marks(getActualTotalAtRequiredSee()) + ", which rounds to "
                        + getRoundedTotalAtRequiredSee() + ".";
        }
    }
}

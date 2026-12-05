package com.gradegoal.service;

import com.gradegoal.model.Grade;
import com.gradegoal.model.GoalStatus;
import com.gradegoal.model.RemainingSubjectPlan;
import com.gradegoal.model.SgpaGoalResult;
import com.gradegoal.model.Subject;
import com.gradegoal.model.SubjectGoalResult;
import com.gradegoal.util.InputValidator;
import com.gradegoal.util.MarkMath;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The two goal features of the Academic Goal Planner.
 *
 * 1. Subject Grade Goal Predictor – minimum SEE marks for a desired grade in one subject.
 * 2. Desired SGPA Planner – SEE targets in the remaining subjects for a desired SGPA.
 *
 * Both respect the rounding rule: a grade needs an ACTUAL total of (grade minimum − 0.5),
 * e.g. 89.5 for O, because that rounds up to 90.
 */
public class GoalPredictor {

    /** Weighted grade points are multiplied by 100 so the optimiser can work with whole numbers. */
    private static final BigDecimal SCALE = BigDecimal.valueOf(100);

    /** Passing grades from lowest to highest (used for the "same grade everywhere" suggestion). */
    private static final Grade[] PASSING_GRADES_ASCENDING = {
            Grade.C, Grade.B, Grade.B_PLUS, Grade.A, Grade.A_PLUS, Grade.O
    };

    private final SGPACalculator sgpaCalculator;

    public GoalPredictor(SGPACalculator sgpaCalculator) {
        this.sgpaCalculator = sgpaCalculator;
    }

    // ------------------------------------------------------------------------------------
    // 1. Subject Grade Goal Predictor
    // ------------------------------------------------------------------------------------

    /**
     * Minimum SEE marks needed in one subject to reach the target grade.
     * Example: CIE average 25 + internal 17 = 42 secured; grade O needs an actual total of
     * 89.5, so the required SEE is 89.5 − 42 = 47.5.
     */
    public SubjectGoalResult predictSubjectGoal(Subject subject, Grade targetGrade) {
        List<String> missing = subject.getMissingAssessmentFields();
        if (!missing.isEmpty()) {
            return new SubjectGoalResult(GoalStatus.MORE_INFO_REQUIRED,
                    List.of(subject.getName() + " is missing: " + String.join(", ", missing) + "."),
                    subject, targetGrade, null, null);
        }

        double secured = GradeCalculator.securedMarks(subject);
        double requiredSee = GradeCalculator.requiredSeeForGrade(secured, targetGrade);

        if (requiredSee <= 0) {
            return new SubjectGoalResult(GoalStatus.ALREADY_ACHIEVED, null, subject, targetGrade, secured, 0.0);
        }
        if (requiredSee > InputValidator.SEE_MAX) {
            return new SubjectGoalResult(GoalStatus.NOT_ACHIEVABLE, null, subject, targetGrade, secured, requiredSee);
        }
        return new SubjectGoalResult(GoalStatus.ACHIEVABLE, null, subject, targetGrade, secured, requiredSee);
    }

    // ------------------------------------------------------------------------------------
    // 2. Desired SGPA Planner
    // ------------------------------------------------------------------------------------

    /**
     * Works out what the student needs in the subjects whose SEE is still remaining.
     *
     *   Required weighted GP  = Desired SGPA × Total credits
     *   Remaining requirement = Required − Σ(credits × GP) of completed subjects
     *
     * Each remaining subject can only receive whole grades (O, A+, ... F) and its SEE is capped
     * at 50, so the planner checks real grade combinations rather than just an average.
     */
    public SgpaGoalResult planDesiredSgpa(List<Subject> subjects, Double desiredSgpa) {
        Double currentSgpa = sgpaCalculator.calculate(subjects).getSgpa();

        List<String> missing = new ArrayList<>();
        List<Subject> completed = new ArrayList<>();
        List<Subject> remaining = new ArrayList<>();
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal completedCredits = BigDecimal.ZERO;
        BigDecimal remainingCredits = BigDecimal.ZERO;
        int completedCount = 0;
        int remainingCount = 0;

        if (subjects.isEmpty()) {
            missing.add("No subjects found. Add your subjects in the Semester SGPA Calculator.");
        }
        if (desiredSgpa == null) {
            missing.add("Enter your desired SGPA (a value between 0 and 10).");
        }

        for (Subject subject : subjects) {
            BigDecimal credits = MarkMath.decimal(subject.getCredits());
            totalCredits = totalCredits.add(credits);
            if (subject.isSeeCompleted()) {
                completedCount++;
                completedCredits = completedCredits.add(credits);
                List<String> fields = subject.getMissingFields();
                if (fields.isEmpty()) {
                    completed.add(subject);
                } else {
                    missing.add(subject.getName() + " (SEE completed) is missing: " + String.join(", ", fields) + ".");
                }
            } else {
                remainingCount++;
                remainingCredits = remainingCredits.add(credits);
                List<String> fields = subject.getMissingAssessmentFields();
                if (fields.isEmpty()) {
                    remaining.add(subject);
                } else {
                    missing.add(subject.getName() + " (SEE remaining) is missing: " + String.join(", ", fields) + ".");
                }
            }
        }

        if (!missing.isEmpty()) {
            SgpaGoalResult result = new SgpaGoalResult(GoalStatus.MORE_INFO_REQUIRED, missing);
            fillCommonFields(result, currentSgpa, desiredSgpa, totalCredits, completedCredits, remainingCredits,
                    completedCount, remainingCount);
            return result;
        }

        // Weighted grade points already secured in completed subjects.
        BigDecimal securedPoints = BigDecimal.ZERO;
        for (Subject subject : completed) {
            securedPoints = securedPoints.add(weightedPoints(subject.getCredits(), GradeCalculator.grade(subject)));
        }

        // For every remaining subject: marks secured so far, worst grade (SEE = 0), best grade (SEE = 50).
        int n = remaining.size();
        double[] securedMarks = new double[n];
        Grade[] lowest = new Grade[n];
        Grade[] highest = new Grade[n];
        BigDecimal minimumPoints = securedPoints;
        BigDecimal maximumPoints = securedPoints;
        for (int i = 0; i < n; i++) {
            Subject subject = remaining.get(i);
            securedMarks[i] = GradeCalculator.securedMarks(subject);
            lowest[i] = Grade.fromActualTotal(securedMarks[i]);
            highest[i] = Grade.fromActualTotal(MarkMath.add(securedMarks[i], InputValidator.SEE_MAX));
            minimumPoints = minimumPoints.add(weightedPoints(subject.getCredits(), lowest[i]));
            maximumPoints = maximumPoints.add(weightedPoints(subject.getCredits(), highest[i]));
        }

        BigDecimal requiredPoints = MarkMath.decimal(desiredSgpa).multiply(totalCredits);
        BigDecimal remainingRequirement = requiredPoints.subtract(securedPoints);

        GoalStatus status;
        Grade[] chosen;
        if (requiredPoints.compareTo(minimumPoints) <= 0) {
            status = GoalStatus.ALREADY_ACHIEVED;
            chosen = lowest;
        } else if (requiredPoints.compareTo(maximumPoints) > 0) {
            status = GoalStatus.NOT_ACHIEVABLE;
            chosen = highest;
        } else {
            status = GoalStatus.ACHIEVABLE;
            chosen = findBalancedPlan(remaining, securedMarks, lowest, highest, remainingRequirement);
        }

        List<RemainingSubjectPlan> plans = new ArrayList<>();
        BigDecimal projectedPoints = securedPoints;
        for (int i = 0; i < n; i++) {
            Subject subject = remaining.get(i);
            double requiredSee = Math.max(0, GradeCalculator.requiredSeeForGrade(securedMarks[i], chosen[i]));
            plans.add(new RemainingSubjectPlan(subject, GradeCalculator.cieAverage(subject),
                    subject.getInternalMarks(), chosen[i], requiredSee, lowest[i], highest[i]));
            projectedPoints = projectedPoints.add(weightedPoints(subject.getCredits(), chosen[i]));
        }

        SgpaGoalResult result = new SgpaGoalResult(status, null);
        fillCommonFields(result, currentSgpa, desiredSgpa, totalCredits, completedCredits, remainingCredits,
                completedCount, remainingCount);
        result.setMaximumAchievableSgpa(MarkMath.divide(maximumPoints, totalCredits));
        result.setMinimumGuaranteedSgpa(MarkMath.divide(minimumPoints, totalCredits));
        result.setProjectedSgpa(MarkMath.divide(projectedPoints, totalCredits));
        if (remainingCredits.signum() > 0) {
            result.setRequiredAverageGradePoint(Math.max(0, MarkMath.divide(remainingRequirement, remainingCredits)));
        }
        result.setRemainingPlans(plans);
        if (status == GoalStatus.ACHIEVABLE) {
            result.setUniformTargetGrade(findUniformGrade(remaining, lowest, highest, securedPoints, requiredPoints));
        }
        return result;
    }

    private void fillCommonFields(SgpaGoalResult result, Double currentSgpa, Double desiredSgpa,
                                  BigDecimal totalCredits, BigDecimal completedCredits, BigDecimal remainingCredits,
                                  int completedCount, int remainingCount) {
        result.setCurrentSgpa(currentSgpa);
        result.setDesiredSgpa(desiredSgpa);
        result.setTotalCredits(totalCredits.doubleValue());
        result.setCompletedCredits(completedCredits.doubleValue());
        result.setRemainingCredits(remainingCredits.doubleValue());
        result.setCompletedSubjectCount(completedCount);
        result.setRemainingSubjectCount(remainingCount);
    }

    private static BigDecimal weightedPoints(double credits, Grade grade) {
        return MarkMath.decimal(credits).multiply(BigDecimal.valueOf(grade.getGradePoint()));
    }

    /**
     * Chooses one grade per remaining subject so that the total weighted grade points reach the
     * requirement with the least SEE effort. Effort is measured as (requiredSEE / 50)², which
     * prefers spreading the work evenly over demanding a near-perfect score in one subject.
     *
     * This is a small "knapsack" style dynamic programme over weighted grade points, so it
     * always respects real grade boundaries and different subject credits.
     */
    private Grade[] findBalancedPlan(List<Subject> remaining, double[] securedMarks, Grade[] lowest,
                                     Grade[] highest, BigDecimal remainingRequirement) {
        int n = remaining.size();
        int target = remainingRequirement.multiply(SCALE).setScale(0, RoundingMode.CEILING).intValueExact();

        double[] best = new double[target + 1];
        Arrays.fill(best, Double.MAX_VALUE);
        best[0] = 0;
        Grade[][] choice = new Grade[n][target + 1];
        int[][] previous = new int[n][target + 1];

        for (int i = 0; i < n; i++) {
            double[] next = new double[target + 1];
            Arrays.fill(next, Double.MAX_VALUE);
            List<Grade> options = gradesBetween(lowest[i], highest[i]);
            for (int reached = 0; reached <= target; reached++) {
                if (best[reached] == Double.MAX_VALUE) {
                    continue;
                }
                for (Grade grade : options) {
                    int points = weightedPoints(remaining.get(i).getCredits(), grade).multiply(SCALE)
                            .setScale(0, RoundingMode.HALF_UP).intValueExact();
                    int newReached = Math.min(target, reached + points);
                    double cost = best[reached] + effort(securedMarks[i], grade);
                    if (cost < next[newReached]) {
                        next[newReached] = cost;
                        choice[i][newReached] = grade;
                        previous[i][newReached] = reached;
                    }
                }
            }
            best = next;
        }

        if (best[target] == Double.MAX_VALUE) {
            return highest.clone();   // cannot happen when status is ACHIEVABLE, kept as a safe fallback
        }
        Grade[] plan = new Grade[n];
        int reached = target;
        for (int i = n - 1; i >= 0; i--) {
            plan[i] = choice[i][reached];
            reached = previous[i][reached];
        }
        return plan;
    }

    /** Effort of reaching a grade: squared share of the SEE paper needed (plus a tiny tie-breaker). */
    private static double effort(double securedMarks, Grade grade) {
        double see = Math.max(0, GradeCalculator.requiredSeeForGrade(securedMarks, grade));
        double share = see / InputValidator.SEE_MAX;
        return share * share + see * 1e-6;
    }

    /** All grades between the worst and best reachable grade (inclusive). */
    private static List<Grade> gradesBetween(Grade lowest, Grade highest) {
        List<Grade> grades = new ArrayList<>();
        for (Grade grade : Grade.values()) {
            if (grade.getGradePoint() >= lowest.getGradePoint() && grade.getGradePoint() <= highest.getGradePoint()) {
                grades.add(grade);
            }
        }
        return grades;
    }

    /**
     * Lowest single grade that, achieved in every remaining subject, reaches the goal.
     * Returns null if some subject cannot reach that grade.
     */
    private Grade findUniformGrade(List<Subject> remaining, Grade[] lowest, Grade[] highest,
                                   BigDecimal securedPoints, BigDecimal requiredPoints) {
        for (Grade grade : PASSING_GRADES_ASCENDING) {
            BigDecimal points = securedPoints;
            boolean reachableEverywhere = true;
            for (int i = 0; i < remaining.size(); i++) {
                if (highest[i].getGradePoint() < grade.getGradePoint()) {
                    reachableEverywhere = false;
                    break;
                }
                Grade effective = lowest[i].getGradePoint() > grade.getGradePoint() ? lowest[i] : grade;
                points = points.add(weightedPoints(remaining.get(i).getCredits(), effective));
            }
            if (reachableEverywhere && points.compareTo(requiredPoints) >= 0) {
                return grade;
            }
        }
        return null;
    }
}

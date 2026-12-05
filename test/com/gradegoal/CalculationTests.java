package com.gradegoal;

import com.gradegoal.model.Grade;
import com.gradegoal.model.GoalStatus;
import com.gradegoal.model.RemainingSubjectPlan;
import com.gradegoal.model.SemesterSummary;
import com.gradegoal.model.SgpaGoalResult;
import com.gradegoal.model.Subject;
import com.gradegoal.model.SubjectGoalResult;
import com.gradegoal.service.FileStorageService;
import com.gradegoal.service.GoalPredictor;
import com.gradegoal.service.GradeCalculator;
import com.gradegoal.service.SGPACalculator;
import com.gradegoal.util.SampleData;
import com.gradegoal.util.ValidationException;

import java.io.File;
import java.util.List;

/**
 * Plain-Java test runner (no JUnit needed) for every calculation rule in the specification.
 * Run with: run-tests.bat  (or: java -cp out com.gradegoal.CalculationTests)
 */
public class CalculationTests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        SGPACalculator sgpaCalculator = new SGPACalculator();
        GoalPredictor predictor = new GoalPredictor(sgpaCalculator);

        section("CIE average and final total");
        Subject s = new Subject("Example", 4, 24.0, 27.0, 18.0, 42.0);
        check("CIE average (24 + 27) / 2 = 25.5", GradeCalculator.cieAverage(s), 25.5);
        check("Actual final total 25.5 + 18 + 42 = 85.5", GradeCalculator.actualFinalTotal(s), 85.5);
        check("Rounded final total = 86", GradeCalculator.roundedFinalTotal(s), 86);
        check("Grade A+", GradeCalculator.grade(s), Grade.A_PLUS);
        check("Grade point 9", GradeCalculator.gradePoint(s), 9);
        check("Actual total is kept (still 85.5 after rounding)", GradeCalculator.actualFinalTotal(s), 85.5);

        section("Internal marks are never derived from CIE");
        s.setCie1(10.0);
        s.setCie2(12.0);
        check("Internal marks unchanged after CIE edits", s.getInternalMarks(), 18.0);
        check("New CIE average 11", GradeCalculator.cieAverage(s), 11.0);

        section("Rounding table from the specification");
        double[] actuals = {89.4, 89.5, 89.7, 85.4, 85.75, 79.5, 69.5, 59.5, 54.9, 49.4, 49.5};
        int[] rounded = {89, 90, 90, 85, 86, 80, 70, 60, 55, 49, 50};
        Grade[] grades = {Grade.A_PLUS, Grade.O, Grade.O, Grade.A_PLUS, Grade.A_PLUS, Grade.A_PLUS,
                Grade.A, Grade.B_PLUS, Grade.B, Grade.F, Grade.C};
        int[] points = {9, 10, 10, 9, 9, 9, 8, 7, 6, 0, 5};
        for (int i = 0; i < actuals.length; i++) {
            check(actuals[i] + " -> " + rounded[i], Grade.roundFinalTotal(actuals[i]), rounded[i]);
            check(actuals[i] + " -> " + grades[i] + " (" + points[i] + ")",
                    Grade.fromActualTotal(actuals[i]).getGradePoint(), points[i]);
        }
        check("89.5 receives O", Grade.fromActualTotal(89.5), Grade.O);
        check("49.5 receives C", Grade.fromActualTotal(49.5), Grade.C);

        section("Decimal precision (no floating-point drift)");
        Subject precise = new Subject("Precise", 3, 24.3, 24.4, 17.15, 48.0);
        check("24.35 + 17.15 + 48 = 89.5 exactly", GradeCalculator.actualFinalTotal(precise), 89.5);
        check("...which rounds to 90 (O)", GradeCalculator.grade(precise), Grade.O);
        Subject drift = new Subject("Drift", 3, 0.1, 0.2, 0.2, 49.2);   // 0.15 + 0.2 + 49.2 = 49.55
        check("0.15 + 0.2 + 49.2 = 49.55 -> 50 (C)", GradeCalculator.grade(drift), Grade.C);

        section("Credit-weighted SGPA (sample data)");
        List<Subject> sample = SampleData.createSubjects();
        SemesterSummary summary = sgpaCalculator.calculate(sample);
        check("Total credits 18", summary.getTotalCredits(), 18.0);
        check("Credit points 150", summary.getCreditPoints(), 150.0);
        checkNear("SGPA 150 / 18 = 8.3333", summary.getSgpa(), 8.333333333);
        check("Data Structures 89.5 -> O", GradeCalculator.grade(sample.get(1)), Grade.O);
        check("Operating Systems 49.5 -> C", GradeCalculator.grade(sample.get(4)), Grade.C);

        section("SGPA safety");
        Subject incomplete = new Subject("Incomplete", 3, 20.0, null, 15.0, 40.0);
        SemesterSummary partial = sgpaCalculator.calculate(List.of(sample.get(0), incomplete));
        check("SGPA not calculated when marks are missing", partial.getSgpa(), null);
        check("Missing field is reported", partial.getIssues().get(0).contains("CIE 2"), true);
        check("Empty subject list -> no SGPA", sgpaCalculator.calculate(List.of()).getSgpa(), null);

        section("Subject Grade Goal Predictor");
        Subject goal = new Subject("Goal", 4, 24.0, 26.0, 17.0, null);   // CIE avg 25, internal 17
        SubjectGoalResult o = predictor.predictSubjectGoal(goal, Grade.O);
        check("Status achievable", o.getStatus(), GoalStatus.ACHIEVABLE);
        check("Required SEE 47.5", o.getRequiredSee(), 47.5);
        check("Actual total at required SEE 89.5", o.getActualTotalAtRequiredSee(), 89.5);
        check("Rounded total 90", o.getRoundedTotalAtRequiredSee(), 90);
        check("Grade O", o.getGradeAtRequiredSee(), Grade.O);
        check("Max possible total 92", o.getMaximumPossibleTotal(), 92.0);
        check("Internal marks not modified", goal.getInternalMarks(), 17.0);

        Subject weak = new Subject("Weak", 3, 14.0, 16.0, 10.0, null);   // secured 25
        SubjectGoalResult impossible = predictor.predictSubjectGoal(weak, Grade.O);
        check("O not achievable with 25 secured", impossible.getStatus(), GoalStatus.NOT_ACHIEVABLE);
        check("Required SEE shown as 64.5", impossible.getRequiredSee(), 64.5);
        check("Max achievable grade A (75)", impossible.getMaximumAchievableGrade(), Grade.A);

        Subject strong = new Subject("Strong", 3, 30.0, 30.0, 20.0, null);   // secured 50
        check("C already secured with 50", predictor.predictSubjectGoal(strong, Grade.C).getStatus(),
                GoalStatus.ALREADY_ACHIEVED);
        check("B needs 4.5 SEE", predictor.predictSubjectGoal(strong, Grade.B).getRequiredSee(), 4.5);
        check("Missing marks -> more info", predictor.predictSubjectGoal(
                new Subject("X", 3), Grade.A).getStatus(), GoalStatus.MORE_INFO_REQUIRED);

        section("Desired SGPA Planner");
        // Sample: Maths (A+, 4cr) and EVS (A, 1cr) completed = 36 + 8 = 44 points secured.
        SgpaGoalResult plan = predictor.planDesiredSgpa(sample, 8.75);
        check("8.75 achievable", plan.getStatus(), GoalStatus.ACHIEVABLE);
        check("Completed subjects 2", plan.getCompletedSubjectCount(), 2);
        check("Remaining subjects 4", plan.getRemainingSubjectCount(), 4);
        checkNear("Required average GP = (157.5 - 44) / 13 = 8.7308", plan.getRequiredAverageGradePoint(), 8.730769231);
        check("Plan projected SGPA >= 8.75", plan.getProjectedSgpa() >= 8.75 - 1e-9, true);
        boolean seeWithinLimits = true;
        for (RemainingSubjectPlan p : plan.getRemainingPlans()) {
            seeWithinLimits &= p.getRequiredSee() >= 0 && p.getRequiredSee() <= 50;
            seeWithinLimits &= Grade.fromActualTotal(p.getResultingActualTotal()) == p.getRecommendedGrade();
            System.out.println("      " + p.getSubjectName() + ": " + p.getRecommendedGrade()
                    + " needs SEE " + p.getRequiredSee());
        }
        check("Every recommended SEE is 0-50 and gives the stated grade", seeWithinLimits, true);

        SgpaGoalResult tooHigh = predictor.planDesiredSgpa(sample, 9.9);
        check("9.9 not achievable", tooHigh.getStatus(), GoalStatus.NOT_ACHIEVABLE);
        check("Max achievable SGPA reported", tooHigh.getMaximumAchievableSgpa() != null, true);
        System.out.println("      max achievable = " + tooHigh.getMaximumAchievableSgpa());

        SgpaGoalResult easy = predictor.planDesiredSgpa(sample, 2.4);
        check("2.4 already guaranteed (min = 44 / 18 = 2.44)", easy.getStatus(), GoalStatus.ALREADY_ACHIEVED);

        SgpaGoalResult noTarget = predictor.planDesiredSgpa(sample, null);
        check("No desired SGPA -> more info", noTarget.getStatus(), GoalStatus.MORE_INFO_REQUIRED);

        // Discrete boundaries: one remaining 4-credit subject that can reach at most A+ (9).
        Subject done = new Subject("Done", 4, 30.0, 30.0, 20.0, 50.0);   // 100 -> O
        done.setSeeCompleted(true);
        Subject capped = new Subject("Capped", 4, 15.0, 15.0, 15.0, null);   // secured 30, max 80 -> A+
        SgpaGoalResult discrete = predictor.planDesiredSgpa(List.of(done, capped), 9.6);
        check("Average-GP 9.2 would look possible, but A+ max makes 9.6 impossible",
                discrete.getStatus(), GoalStatus.NOT_ACHIEVABLE);
        checkNear("Max achievable = (40 + 36) / 8 = 9.5", discrete.getMaximumAchievableSgpa(), 9.5);

        // Different credits: the 4-credit subject should carry the extra grade point.
        Subject big = new Subject("Big", 4, 25.0, 25.0, 15.0, null);   // secured 40
        Subject small = new Subject("Small", 1, 25.0, 25.0, 15.0, null);   // secured 40
        SgpaGoalResult credits = predictor.planDesiredSgpa(List.of(big, small), 8.0);
        check("Different credits handled (achievable)", credits.getStatus(), GoalStatus.ACHIEVABLE);
        check("Projected >= 8.0", credits.getProjectedSgpa() >= 8.0 - 1e-9, true);

        Subject missingSee = new Subject("Finished but no SEE", 3, 20.0, 20.0, 15.0, null);
        missingSee.setSeeCompleted(true);
        check("Completed subject without SEE -> more info",
                predictor.planDesiredSgpa(List.of(missingSee), 7.0).getStatus(), GoalStatus.MORE_INFO_REQUIRED);

        section("Validation");
        expectError("CIE 1 = 31 rejected", () -> new Subject("V", 3).setCie1(31.0));
        expectError("Internal = 21 rejected", () -> new Subject("V", 3).setInternalMarks(21.0));
        expectError("SEE = 50.5 rejected", () -> new Subject("V", 3).setExpectedSee(50.5));
        expectError("Credits = 0 rejected", () -> new Subject("V", 0));
        expectError("Empty name rejected", () -> new Subject("  ", 3));
        expectError("Letters in a number rejected",
                () -> com.gradegoal.util.InputValidator.parseMark("2a", 30, "CIE 1"));
        check("Blank mark is 'not entered', not zero",
                com.gradegoal.util.InputValidator.parseMark("  ", 30, "CIE 1"), null);

        section("Save and load");
        FileStorageService storage = new FileStorageService();
        File temp = File.createTempFile("gradegoal", ".json");
        temp.deleteOnExit();
        storage.save(sample, 8.75, temp);
        FileStorageService.SavedData loaded = storage.load(temp);
        check("Subjects restored", loaded.getSubjects().size(), 6);
        check("Desired SGPA restored", loaded.getDesiredSgpa(), 8.75);
        check("Decimal SEE restored", loaded.getSubjects().get(1).getExpectedSee(), 45.5);
        check("SEE-completed flag restored", loaded.getSubjects().get(0).isSeeCompleted(), true);
        checkNear("Same SGPA after reload", sgpaCalculator.calculate(loaded.getSubjects()).getSgpa(), 8.333333333);

        System.out.println();
        System.out.println("==============================================");
        System.out.println(" " + passed + " passed, " + failed + " failed");
        System.out.println("==============================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("-- " + title);
    }

    private static void check(String name, Object actual, Object expected) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        report(name, ok, actual, expected);
    }

    private static void checkNear(String name, Double actual, double expected) {
        boolean ok = actual != null && Math.abs(actual - expected) < 1e-6;
        report(name, ok, actual, expected);
    }

    private static void expectError(String name, Runnable action) {
        try {
            action.run();
            report(name, false, "no error", "ValidationException");
        } catch (ValidationException e) {
            report(name + "  [" + e.getMessage() + "]", true, null, null);
        }
    }

    private static void report(String name, boolean ok, Object actual, Object expected) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name + "  (expected " + expected + ", got " + actual + ")");
        }
    }
}

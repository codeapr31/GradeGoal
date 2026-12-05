package com.gradegoal.service;

import com.gradegoal.model.SemesterSummary;
import com.gradegoal.model.Subject;
import com.gradegoal.util.MarkMath;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Credit-weighted semester SGPA:
 *
 *   SGPA = Σ(Credits × Grade Points) / Σ(Credits)
 *
 * Grade points come from each subject's ROUNDED final total.
 */
public class SGPACalculator {

    public SemesterSummary calculate(List<Subject> subjects) {
        List<String> issues = new ArrayList<>();
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal creditPoints = BigDecimal.ZERO;

        if (subjects.isEmpty()) {
            issues.add("No subjects have been entered. Add at least one subject.");
        }

        for (Subject subject : subjects) {
            BigDecimal credits = MarkMath.decimal(subject.getCredits());
            totalCredits = totalCredits.add(credits);

            Integer gradePoint = GradeCalculator.gradePoint(subject);
            if (gradePoint == null) {
                issues.add(subject.getName() + ": missing " + String.join(", ", subject.getMissingFields()));
            } else {
                creditPoints = creditPoints.add(credits.multiply(BigDecimal.valueOf(gradePoint)));
            }
        }

        Double sgpa = null;
        if (issues.isEmpty() && totalCredits.signum() > 0) {   // guards against division by zero
            sgpa = MarkMath.divide(creditPoints, totalCredits);
        }
        return new SemesterSummary(subjects.size(), totalCredits.doubleValue(),
                creditPoints.doubleValue(), sgpa, issues);
    }
}

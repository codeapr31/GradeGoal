package com.gradegoal.model;

import java.util.List;

/**
 * Common parent for the results of the two goal features.
 *
 * Inheritance: status and missing-information handling are shared here instead of
 * being duplicated in both result classes.
 * Polymorphism: each subclass overrides {@link #getSummaryMessage()}, so the GUI can
 * show the explanation of any result without knowing which kind of result it is.
 */
public abstract class GoalResult {

    private final GoalStatus status;
    private final List<String> missingInformation;

    protected GoalResult(GoalStatus status, List<String> missingInformation) {
        this.status = status;
        this.missingInformation = missingInformation == null ? List.of() : List.copyOf(missingInformation);
    }

    public GoalStatus getStatus() {
        return status;
    }

    /** Human-readable list of the inputs that are still missing (empty when complete). */
    public List<String> getMissingInformation() {
        return missingInformation;
    }

    /** True when the calculation had all the information it needed. */
    public boolean isCalculated() {
        return status != GoalStatus.MORE_INFO_REQUIRED;
    }

    /** True for "achievable" and "already achieved". */
    public boolean isReachable() {
        return status == GoalStatus.ACHIEVABLE || status == GoalStatus.ALREADY_ACHIEVED;
    }

    /** Explanation of the result in plain language. */
    public abstract String getSummaryMessage();
}

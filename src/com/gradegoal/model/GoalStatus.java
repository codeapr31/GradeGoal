package com.gradegoal.model;

/** The possible outcomes of any goal calculation. */
public enum GoalStatus {

    ACHIEVABLE("Target achievable"),
    ALREADY_ACHIEVED("Target already achieved"),
    NOT_ACHIEVABLE("Target not achievable"),
    MORE_INFO_REQUIRED("More subject information required");

    private final String label;

    GoalStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

package com.gradegoal.service;

/**
 * Implemented by every screen that shows subject data.
 * When marks change anywhere, the data store calls this method on all listeners, so the
 * SGPA Calculator, Goal Planner and Dashboard always stay in sync (interface polymorphism).
 */
public interface SubjectDataListener {

    /**
     * @param source the object that made the change (may be null). A listener can use it to
     *               avoid refreshing the very component the user is typing in.
     */
    void onSubjectDataChanged(Object source);
}

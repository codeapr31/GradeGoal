package com.gradegoal.service;

import com.gradegoal.model.Subject;
import com.gradegoal.util.InputValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Holds the student's data (subjects + desired SGPA) in memory and tells every
 * registered screen when it changes. All screens share one instance.
 */
public class AcademicDataStore {

    private final List<Subject> subjects = new ArrayList<>();
    private final List<SubjectDataListener> listeners = new ArrayList<>();
    private Double desiredSgpa;
    private boolean unsavedChanges;

    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }

    public int getSubjectCount() {
        return subjects.size();
    }

    public Subject getSubject(int index) {
        return subjects.get(index);
    }

    public void addSubject(Subject subject, Object source) {
        subjects.add(Objects.requireNonNull(subject));
        notifyDataChanged(source);
    }

    public void removeSubject(int index, Object source) {
        subjects.remove(index);
        notifyDataChanged(source);
    }

    /** Removes every subject (used by "Reset Calculator"). */
    public void clearSubjects(Object source) {
        subjects.clear();
        notifyDataChanged(source);
    }

    /** Replaces everything, e.g. after loading a file. */
    public void replaceAll(List<Subject> newSubjects, Double newDesiredSgpa, Object source, boolean markAsSaved) {
        subjects.clear();
        subjects.addAll(newSubjects);
        desiredSgpa = InputValidator.checkRange(newDesiredSgpa, 0, InputValidator.SGPA_MAX, "Desired SGPA");
        notifyDataChanged(source);
        if (markAsSaved) {
            unsavedChanges = false;
        }
    }

    public Double getDesiredSgpa() {
        return desiredSgpa;
    }

    public void setDesiredSgpa(Double value, Object source) {
        InputValidator.checkRange(value, 0, InputValidator.SGPA_MAX, "Desired SGPA");
        if (Objects.equals(desiredSgpa, value)) {
            return;
        }
        desiredSgpa = value;
        notifyDataChanged(source);
    }

    /**
     * Resets the Academic Goal Planner: clears the desired SGPA and all "SEE completed" flags.
     * Subject marks (including internal marks) are NOT modified.
     */
    public void resetGoalPlanner(Object source) {
        desiredSgpa = null;
        for (Subject subject : subjects) {
            subject.setSeeCompleted(false);
        }
        notifyDataChanged(source);
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    public void markSaved() {
        unsavedChanges = false;
    }

    public void addListener(SubjectDataListener listener) {
        listeners.add(listener);
    }

    /** Call after modifying a Subject directly so every screen refreshes. */
    public void notifyDataChanged(Object source) {
        unsavedChanges = true;
        for (SubjectDataListener listener : new ArrayList<>(listeners)) {
            listener.onSubjectDataChanged(source);
        }
    }
}

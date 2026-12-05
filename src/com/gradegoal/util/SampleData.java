package com.gradegoal.util;

import com.gradegoal.model.Subject;

import java.util.ArrayList;
import java.util.List;

/**
 * Sample semester used on first launch (and by "Load Sample Data").
 * Every value can be edited or removed by the user.
 *
 * Expected results:
 *   Engineering Mathematics III  4 cr  25.5 + 18 + 42   = 85.5 -> 86  A+ (9)
 *   Data Structures              4 cr  27   + 17 + 45.5 = 89.5 -> 90  O  (10)
 *   Digital Design               3 cr  21   + 15 + 34   = 70   -> 70  A  (8)
 *   Object Oriented Programming  3 cr  25   + 17 + 44   = 86   -> 86  A+ (9)
 *   Operating Systems            3 cr  19.5 + 14 + 16   = 49.5 -> 50  C  (5)
 *   Environmental Studies        1 cr  23   + 16 + 40   = 79   -> 79  A  (8)
 *   SGPA = 150 / 18 = 8.33
 */
public final class SampleData {

    public static final double SAMPLE_DESIRED_SGPA = 8.75;

    private SampleData() {
    }

    public static List<Subject> createSubjects() {
        List<Subject> subjects = new ArrayList<>();
        Subject maths = new Subject("Engineering Mathematics III", 4, 24.0, 27.0, 18.0, 42.0);
        maths.setSeeCompleted(true);
        subjects.add(maths);
        subjects.add(new Subject("Data Structures", 4, 26.0, 28.0, 17.0, 45.5));
        subjects.add(new Subject("Digital Design", 3, 20.0, 22.0, 15.0, 34.0));
        subjects.add(new Subject("Object Oriented Programming", 3, 25.0, 25.0, 17.0, 44.0));
        subjects.add(new Subject("Operating Systems", 3, 18.0, 21.0, 14.0, 16.0));
        Subject evs = new Subject("Environmental Studies", 1, 22.0, 24.0, 16.0, 40.0);
        evs.setSeeCompleted(true);
        subjects.add(evs);
        return subjects;
    }
}

# Grade Goal – Student Academic Goal Planning System

A Java Swing desktop app that helps engineering students:

- calculate their **semester SGPA** from credits, CIE marks, internal marks and expected SEE marks
- track subject-wise performance
- predict the **minimum SEE marks** needed for a desired grade in any subject
- plan a **desired SGPA** and see the SEE targets needed in the remaining subjects

It uses a modern dark interface (navy, blue, purple and cyan), stores data in a local JSON file, and needs **no external libraries**.

![Dashboard](docs/screenshots/dashboard.png)

---

## 1. Requirements

| Item | Requirement |
|---|---|
| JDK | **21 or newer** (works on JDK 21 – 27). Code is compiled with `--release 21`. |
| External libraries | **None.** The dark theme is built with standard Swing, so FlatLaf is not needed. |
| OS | Windows 10/11 (Windows Terminal, PowerShell or cmd). Also runs on macOS/Linux. |

Check your JDK in Windows Terminal:

```
java -version
javac -version
```

Both should show version 21 or higher. If `javac` is not found, install a JDK (for example Eclipse Temurin or Oracle JDK) and add its `bin` folder to `PATH`.

---

## 2. Running the application (Windows Terminal)

Open Windows Terminal **inside the `GradeGoal` folder** (the one containing this README).

### Option A – Run the prebuilt JAR (fastest)

```
java -jar GradeGoal.jar
```

### Option B – Build and run with the scripts

```
.\build.bat
.\run.bat
```

`build.bat` compiles everything into `out\` and creates a fresh `GradeGoal.jar`. `run.bat` builds first if needed, then starts the app.

### Option C – Compile manually (JDK 21 – 27)

**PowerShell** (the default in Windows Terminal):

```powershell
javac --release 21 -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out com.gradegoal.main.Main
```

**Command Prompt (cmd):**

```bat
dir /s /b src\*.java > sources.txt
javac --release 21 -encoding UTF-8 -d out @sources.txt
java -cp out com.gradegoal.main.Main
```

> If your folder path contains spaces, use Option B or the PowerShell commands. The scripts handle spaces automatically.

### Option D – IDE (IntelliJ IDEA / Eclipse / VS Code)

1. Open the `GradeGoal` folder as a project.
2. Mark `src` as the **Sources Root** (IntelliJ: right-click `src` → *Mark Directory as* → *Sources Root*).
3. Set the project SDK to JDK 21 or newer.
4. Run `com.gradegoal.main.Main`.

### Running the calculation tests

```
.\run-tests.bat
```

This runs **83 automated checks** covering every rule in the specification: CIE average, final totals, the rounding table (89.5 → O, 49.5 → C), credit-weighted SGPA, the grade predictor, the SGPA planner, validation, and save/load. Expected last line: `83 passed, 0 failed`.

---

## 3. Project folder structure

```
GradeGoal/
├── README.md                     ← this file
├── SAMPLE_DATA.md                ← sample inputs + expected outputs for testing
├── GradeGoal.jar                 ← prebuilt runnable app
├── build.bat / run.bat           ← Windows build & run scripts
├── run-tests.bat                 ← Windows test runner
├── build.sh / run-tests.sh       ← macOS / Linux equivalents
├── sample-data/
│   └── grade-goal-sample.json    ← sample file you can open with "Load Data"
├── docs/screenshots/             ← screenshots of every screen
├── test/com/gradegoal/
│   └── CalculationTests.java     ← plain-Java test suite (no JUnit needed)
└── src/com/gradegoal/
    ├── main/
    │   └── Main.java                     entry point
    ├── model/                            data + results (no GUI code)
    │   ├── Grade.java                    grading scale enum + rounding rule
    │   ├── Subject.java                  one subject (validated, encapsulated)
    │   ├── GoalStatus.java               achievable / already achieved / ...
    │   ├── GoalResult.java               abstract parent of goal results
    │   ├── SubjectGoalResult.java        grade predictor result
    │   ├── SgpaGoalResult.java           SGPA planner result
    │   ├── RemainingSubjectPlan.java     SEE target for one remaining subject
    │   └── SemesterSummary.java          SGPA calculation result
    ├── service/                          calculation logic + storage
    │   ├── GradeCalculator.java          CIE average, totals, rounding, grades
    │   ├── SGPACalculator.java           credit-weighted SGPA
    │   ├── GoalPredictor.java            grade predictor + desired SGPA planner
    │   ├── AcademicDataStore.java        shared data + change notifications
    │   ├── SubjectDataListener.java      interface implemented by every screen
    │   └── FileStorageService.java       JSON save / load
    ├── util/
    │   ├── InputValidator.java           all validation rules
    │   ├── ValidationException.java
    │   ├── MarkMath.java                 exact decimal arithmetic (BigDecimal)
    │   ├── DisplayFormat.java            number formatting for display
    │   ├── JsonUtil.java                 tiny JSON reader/writer
    │   └── SampleData.java               sample semester
    └── view/                             Swing GUI
        ├── MainFrame.java                window, sidebar, navigation, save/load
        ├── BaseSectionPanel.java         abstract parent of all screens
        ├── DashboardPanel.java
        ├── SemesterCalculatorPanel.java
        ├── AcademicGoalPlannerPanel.java
        ├── SubjectGoalPredictorPanel.java
        ├── DesiredSgpaPlannerPanel.java
        ├── AboutPanel.java
        ├── ChartPanel.java               subject performance bar chart
        ├── SubjectFormDialog.java        add / edit subject dialog
        ├── Theme.java                    colours, fonts, dark Swing theme
        ├── tables/                       table models
        └── components/                   rounded cards, buttons, inputs, icons ...
```

---

## 4. Using the application

**Dashboard** – current SGPA, total subjects, total credits, desired SGPA, a goal progress bar, a subject performance chart, and quick links to every section.

**Semester SGPA Calculator** – an editable table with Subject Name, Credits, CIE 1, CIE 2, CIE Average, Internal Marks, Expected SEE, Actual Final Total, Rounded Final Total, Grade and Grade Point.
- Double-click a cell to edit it. Shaded columns are calculated automatically.
- **Add Subject**, **Edit**, **Remove**, **Reset** and **Sample Data** buttons; removing and resetting ask for confirmation.
- Invalid values (for example CIE 31 or letters) are rejected with a red message under the table.
- An empty mark means "not entered yet". It is never treated as 0, and the SGPA is only shown once every subject is complete.

![SGPA Calculator](docs/screenshots/sgpa-calculator.png)

**Academic Goal Planner**
- *Subject Grade Goal Predictor* – pick a subject and a desired grade to see the minimum SEE marks, the resulting actual and rounded totals, the grade and grade point, and what happens if you score 50/50.
- *Desired SGPA Planner* – type a desired SGPA, tick the subjects whose SEE is already over, and get the SEE target for every remaining subject. It also shows the current SGPA, difference, required average grade point, maximum achievable SGPA, completed and remaining counts, and the status.
- **Reset Planner** clears the desired SGPA and the "SEE completed" ticks. Subject marks are never changed.

![Desired SGPA Planner](docs/screenshots/sgpa-planner.png)

**Saving and loading** – use **Save Data** / **Load Data** in the sidebar. The default file is
`C:\Users\<you>\GradeGoal\grade-goal-data.json`, which loads automatically when the app starts. On first launch (no saved file) the sample semester is shown. When you close the app with unsaved changes, it asks whether to save them.

---

## 5. Calculation rules (exactly as specified)

| Step | Rule |
|---|---|
| CIE Average | (CIE 1 + CIE 2) / 2, out of 30 |
| Internal Marks | **entered manually**, out of 20. Never calculated and never changed by CIE edits |
| Actual Final Total | CIE Average + Internal Marks + Expected SEE, out of 100. CIE 1 and CIE 2 are never added separately |
| Rounded Final Total | `Math.round(actual)`: .5 and above rounds up. Stored separately; the actual total is kept |
| Grade / Grade Point | from the **rounded** total: O 90–100 (10), A+ 80–89 (9), A 70–79 (8), B+ 60–69 (7), B 55–59 (6), C 50–54 (5), F below 50 (0) |
| SGPA | Σ(Credits × Grade Points) / Σ(Credits), shown to 2 decimals and kept at full precision internally |

**Precision.** All mark arithmetic uses `BigDecimal` (`MarkMath`), so values like 24.35 + 17.15 + 48 give exactly 89.5, never 89.49999…, and round correctly to 90.

**Grade predictor.** The lowest actual total that rounds into a grade is (grade minimum − 0.5). For O that is 89.5, so Required SEE = 89.5 − CIE Average − Internal Marks. If this is 0 or less, the grade is already secured. If it is above 50, the grade is not achievable, and the maximum possible total and grade are shown.

**Desired SGPA planner.**
1. Required weighted GP = Desired SGPA × Total credits.
2. Subtract the weighted GP already secured in completed subjects.
3. Required average GP = remaining requirement / remaining credits (displayed).
4. For each remaining subject, work out the lowest grade (SEE = 0) and the highest grade (SEE = 50). This gives the guaranteed minimum and the maximum achievable SGPA.
5. If the goal is reachable, a small dynamic-programming search picks one real grade per subject. It uses actual credits and actual grade boundaries, so it never relies on an average that the discrete grades can't reach, and it needs the least SEE effort, spread evenly. It also suggests a simple "same grade everywhere" rule when one exists.

---

## 6. How the four OOP principles are used

**Encapsulation**
- Every model field is `private` and accessed through getters and setters.
- `Subject`'s setters validate through `InputValidator`, so a `Subject` can never hold CIE > 30, internal > 20, SEE > 50, non-positive credits or an empty name.
- `AcademicDataStore` returns an unmodifiable list, so subjects can only be changed through its methods. Those methods also notify the screens.

**Abstraction**
- Calculation logic (`GradeCalculator`, `SGPACalculator`, `GoalPredictor`) is completely separate from the GUI. The panels only call simple methods such as `planDesiredSgpa(subjects, desired)` and display the result.
- `GoalResult` (abstract class), `BaseSectionPanel` (abstract class) and `SubjectDataListener` (interface) define *what* a component does without exposing *how*.
- `MarkMath` hides the `BigDecimal` details, and `FileStorageService` hides the JSON format.

**Inheritance** (used only where it removes real duplication)
- `BaseSectionPanel` → `DashboardPanel`, `SemesterCalculatorPanel`, `AcademicGoalPlannerPanel`, `AboutPanel`: the page header, padding and scrolling are written once.
- `GoalResult` → `SubjectGoalResult`, `SgpaGoalResult`: shared status and missing-information handling.
- `RoundedPanel` → `StatCard`: rounded and gradient painting is written once; `StatCard` adds the label layout.
- Custom Swing components extend `JButton`, `JTextField`, `JComboBox` and `BasicScrollBarUI` to restyle them.

**Polymorphism**
- *Method overriding:* `getSummaryMessage()` is overridden in both result classes. `getNavigationTitle()`, `getNavigationIcon()` and `onSubjectDataChanged()` are overridden in every screen. `MainFrame` builds the sidebar from a `Map<String, BaseSectionPanel>` without knowing the concrete classes.
- *Interface polymorphism:* `AcademicDataStore` keeps a `List<SubjectDataListener>` holding the dashboard, the calculator, the planner and the main frame. Editing a mark anywhere calls `onSubjectDataChanged()` on all of them, which is how every screen stays in sync automatically.

---

## 7. Specification checklist

| Requirement | Where / how it is verified |
|---|---|
| Add / remove / edit subjects | Calculator buttons + inline editing; UI test harness |
| CIE average correct | `CalculationTests` (24, 27 → 25.5) |
| Internal marks manual only | No code derives them; test "Internal marks unchanged after CIE edits" |
| Final = CIE Avg + Internal + SEE | `GradeCalculator.actualFinalTotal`; test 25.5 + 18 + 42 = 85.5 |
| Actual and rounded shown separately | Separate table columns and separate values |
| Exact grading scale | `Grade` enum; full rounding table tested |
| 89.5 → 90 → O (10) | Tested + "Data Structures" row in sample data |
| 49.5 → 50 → C (5) | Tested + "Operating Systems" row in sample data |
| SGPA uses rounded grades and is credit-weighted | `SGPACalculator`; sample SGPA 150 / 18 = 8.33 |
| Predictor minimum SEE | Tested: avg 25 + internal 17 → 47.5 for O |
| SGPA planner and different credits | Tested, including a case that only looks possible by average |
| Impossible targets detected | Tested (9.9 → not achievable, max 9.33) |
| Empty / invalid input safe | Document filter blocks letters; validation messages; nulls never treated as 0 |
| Calculator changes reflected in planner | Shared `AcademicDataStore` + listener interface |
| Save / load | JSON round-trip tested |

See **SAMPLE_DATA.md** for step-by-step manual test cases.

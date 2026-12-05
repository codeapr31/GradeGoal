# Sample Input Data and Expected Outputs

Use these cases to check the application by hand. The same values are loaded on first launch and by **Sample Data** in the SGPA Calculator. They are also in `sample-data/grade-goal-sample.json`, which you can open with **Load Data**.

---

## Test 1 – Semester SGPA Calculator (sample semester)

| Subject | Credits | CIE 1 | CIE 2 | CIE Avg | Internal | Expected SEE | Actual Total | Rounded | Grade | GP |
|---|---:|---:|---:|---:|---:|---:|---:|---:|:---:|---:|
| Engineering Mathematics III | 4 | 24 | 27 | 25.5 | 18 | 42 | 85.5 | 86 | A+ | 9 |
| Data Structures | 4 | 26 | 28 | 27 | 17 | 45.5 | **89.5** | **90** | **O** | **10** |
| Digital Design | 3 | 20 | 22 | 21 | 15 | 34 | 70 | 70 | A | 8 |
| Object Oriented Programming | 3 | 25 | 25 | 25 | 17 | 44 | 86 | 86 | A+ | 9 |
| Operating Systems | 3 | 18 | 21 | 19.5 | 14 | 16 | **49.5** | **50** | **C** | **5** |
| Environmental Studies | 1 | 22 | 24 | 23 | 16 | 40 | 79 | 79 | A | 8 |

**Expected results**
- Total subjects: **6**
- Total credits: **18**
- Credit points Σ(C × GP) = 36 + 40 + 24 + 27 + 15 + 8 = **150**
- SGPA = 150 / 18 = 8.3333… → displayed as **8.33**

The Data Structures and Operating Systems rows prove the rounding rule: 89.5 becomes 90 (O, 10) and 49.5 becomes 50 (C, 5).

---

## Test 2 – Rounding rule (edit Expected SEE of one subject)

Use a subject with CIE 1 = 24, CIE 2 = 26 (average 25) and Internal = 17 (secured 42), then change only Expected SEE:

| Expected SEE | Actual Total | Rounded | Grade | GP |
|---:|---:|---:|:---:|---:|
| 47.4 | 89.4 | 89 | A+ | 9 |
| 47.5 | 89.5 | 90 | O | 10 |
| 47.7 | 89.7 | 90 | O | 10 |
| 37.5 | 79.5 | 80 | A+ | 9 |
| 27.5 | 69.5 | 70 | A | 8 |
| 17.5 | 59.5 | 60 | B+ | 7 |
| 12.9 | 54.9 | 55 | B | 6 |
| 7.4 | 49.4 | 49 | F | 0 |
| 7.5 | 49.5 | 50 | C | 5 |

---

## Test 3 – Subject Grade Goal Predictor

Add a subject: **Credits 4, CIE 1 = 24, CIE 2 = 26, Internal = 17** (Expected SEE may be left empty).
Open **Goal Planner → Subject Grade Goal Predictor**, select it and choose grade **O**.

| Output | Expected |
|---|---|
| Minimum SEE marks required | **47.5 / 50** (48 if SEE is awarded in whole marks) |
| Actual final total | **89.5 / 100** |
| Rounded final total | **90 / 100** |
| Expected grade / grade point | **O / 10** |
| Status | **Target achievable** |
| Maximum final total (SEE 50) | 92 → 92, maximum grade **O** |

More predictor cases:

| CIE 1 | CIE 2 | Internal | Desired grade | Expected result |
|---:|---:|---:|:---:|---|
| 14 | 16 | 10 | O | **Not achievable**: needs 64.5. Max 75 → grade **A** |
| 30 | 30 | 20 | C | **Already achieved**: 50 secured, 0 SEE needed |
| 30 | 30 | 20 | B | Needs **4.5** SEE (54.5 → 55 → B) |
| 25 | — | 15 | any | **More subject information required** (CIE 2 missing) |

---

## Test 4 – Desired SGPA Planner (sample semester)

In the sample data, **Engineering Mathematics III** and **Environmental Studies** are ticked as *SEE completed*.
Set **Desired SGPA = 8.75**.

| Output | Expected |
|---|---|
| Current SGPA | 8.33 |
| Desired SGPA | 8.75 |
| SGPA difference | +0.42 |
| Completed / remaining subjects | 2 (5 credits) / 4 (13 credits) |
| Required weighted GP | 8.75 × 18 = 157.5 |
| Already secured | 4 × 9 + 1 × 8 = 44 |
| Required average GP (remaining) | (157.5 − 44) / 13 = **8.73** |
| Maximum achievable SGPA | **9.33** |
| Status | **Target achievable** |

Recommended SEE targets:

| Subject | Credits | CIE Avg | Internal | Required SEE | Grade | GP |
|---|---:|---:|---:|---:|:---:|---:|
| Data Structures | 4 | 27 | 17 | 35.5 / 50 | A+ | 9 |
| Digital Design | 3 | 21 | 15 | 43.5 / 50 | A+ | 9 |
| Object Oriented Programming | 3 | 25 | 17 | 37.5 / 50 | A+ | 9 |
| Operating Systems | 3 | 19.5 | 14 | 36 / 50 | A | 8 |

Plan SGPA = (44 + 36 + 27 + 27 + 24) / 18 = 158 / 18 = **8.78** ≥ 8.75 ✓

Other desired values on the same data:

| Desired SGPA | Expected status |
|---:|---|
| 9.9 | **Target not achievable**: maximum achievable 9.33 |
| 2.4 | **Target already achieved**: guaranteed minimum 44 / 18 = 2.44 |
| *(empty)* | **More subject information required**: enter a desired SGPA |
| 11 | Field shows *"Desired SGPA must be between 0 and 10."* |

---

## Test 5 – Discrete grade boundaries (impossible despite the average)

| Subject | Credits | CIE 1 | CIE 2 | Internal | SEE | SEE completed |
|---|---:|---:|---:|---:|---:|:---:|
| Done | 4 | 30 | 30 | 20 | 50 | ✔ (100 → O) |
| Capped | 4 | 15 | 15 | 15 | — | ✘ (secured 30, max 80 → A+) |

Desired SGPA **9.6** needs an average of 9.2 GP in "Capped". That looks possible, but the only grades available there are A+ (9) or O (10), and O needs 59.5 in SEE, which is more than 50.
Expected: **Target not achievable**, maximum achievable SGPA = (40 + 36) / 8 = **9.50**.

---

## Test 6 – Validation

| Action | Expected |
|---|---|
| Enter CIE 1 = 31 | Red message *"CIE 1 must be between 0 and 30."*; the value is not saved |
| Enter Internal = 21 | *"Internal marks must be between 0 and 20."* |
| Enter SEE = 50.5 | *"Expected SEE must be between 0 and 50."* |
| Type letters in a mark cell | Characters are blocked as you type |
| Credits = 0 | *"Credits must be greater than 0 and at most 30."* |
| Empty subject name | *"Subject name cannot be empty."* |
| Clear a subject's SEE | SGPA shows "—" and the message lists the missing field. It is not treated as 0 |
| Click Calculate SGPA with no subjects | Warning *"No subjects have been entered yet."* |
| Change CIE marks | Internal marks stay exactly as entered |

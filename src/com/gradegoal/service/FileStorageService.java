package com.gradegoal.service;

import com.gradegoal.model.Subject;
import com.gradegoal.util.JsonUtil;
import com.gradegoal.util.ValidationException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Saves and loads the student's data as a small JSON file (no database needed).
 * Default location: {user home}/GradeGoal/grade-goal-data.json
 */
public class FileStorageService {

    public static final String FOLDER_NAME = "GradeGoal";
    public static final String FILE_NAME = "grade-goal-data.json";
    private static final int FORMAT_VERSION = 1;

    /** Data read from a file. */
    public static final class SavedData {
        private final List<Subject> subjects;
        private final Double desiredSgpa;

        public SavedData(List<Subject> subjects, Double desiredSgpa) {
            this.subjects = subjects;
            this.desiredSgpa = desiredSgpa;
        }

        public List<Subject> getSubjects() {
            return subjects;
        }

        public Double getDesiredSgpa() {
            return desiredSgpa;
        }
    }

    public File getDefaultFile() {
        return new File(new File(System.getProperty("user.home"), FOLDER_NAME), FILE_NAME);
    }

    public void save(List<Subject> subjects, Double desiredSgpa, File file) throws IOException {
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create folder " + folder);
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"application\": \"Grade Goal\",\n");
        json.append("  \"formatVersion\": ").append(FORMAT_VERSION).append(",\n");
        json.append("  \"savedAt\": ").append(JsonUtil.quote(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))).append(",\n");
        json.append("  \"desiredSgpa\": ").append(JsonUtil.number(desiredSgpa)).append(",\n");
        json.append("  \"subjects\": [");
        for (int i = 0; i < subjects.size(); i++) {
            Subject s = subjects.get(i);
            json.append(i == 0 ? "\n" : ",\n");
            json.append("    {")
                    .append("\"name\": ").append(JsonUtil.quote(s.getName()))
                    .append(", \"credits\": ").append(JsonUtil.number(s.getCredits()))
                    .append(", \"cie1\": ").append(JsonUtil.number(s.getCie1()))
                    .append(", \"cie2\": ").append(JsonUtil.number(s.getCie2()))
                    .append(", \"internalMarks\": ").append(JsonUtil.number(s.getInternalMarks()))
                    .append(", \"expectedSee\": ").append(JsonUtil.number(s.getExpectedSee()))
                    .append(", \"seeCompleted\": ").append(s.isSeeCompleted())
                    .append("}");
        }
        json.append(subjects.isEmpty() ? "]\n" : "\n  ]\n");
        json.append("}\n");

        Files.writeString(file.toPath(), json.toString(), StandardCharsets.UTF_8);
    }

    public SavedData load(File file) throws IOException {
        if (!file.isFile()) {
            throw new IOException("File not found: " + file);
        }
        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        Object root;
        try {
            root = JsonUtil.parse(text);
        } catch (IllegalArgumentException e) {
            throw new IOException("The file is not valid Grade Goal data. " + e.getMessage());
        }
        if (!(root instanceof Map<?, ?> map) || !(map.get("subjects") instanceof List<?> rawSubjects)) {
            throw new IOException("The file is not valid Grade Goal data (no subject list found).");
        }

        List<Subject> subjects = new ArrayList<>();
        for (int i = 0; i < rawSubjects.size(); i++) {
            if (!(rawSubjects.get(i) instanceof Map<?, ?> entry)) {
                throw new IOException("Subject #" + (i + 1) + " is not valid.");
            }
            try {
                Object name = entry.get("name");
                Double credits = number(entry, "credits");
                if (credits == null) {
                    throw new ValidationException("Credits are required.");
                }
                Subject subject = new Subject(name == null ? null : name.toString(), credits,
                        number(entry, "cie1"), number(entry, "cie2"),
                        number(entry, "internalMarks"), number(entry, "expectedSee"));
                subject.setSeeCompleted(Boolean.TRUE.equals(entry.get("seeCompleted")));
                subjects.add(subject);
            } catch (ValidationException e) {
                throw new IOException("Subject #" + (i + 1) + ": " + e.getMessage());
            }
        }

        Double desired;
        try {
            desired = number(map, "desiredSgpa");
            if (desired != null && (desired < 0 || desired > 10)) {
                throw new ValidationException("Desired SGPA must be between 0 and 10.");
            }
        } catch (ValidationException e) {
            throw new IOException(e.getMessage());
        }
        return new SavedData(subjects, desired);
    }

    private static Double number(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        throw new ValidationException("'" + key + "' must be a number.");
    }
}

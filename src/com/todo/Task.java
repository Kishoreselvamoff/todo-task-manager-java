package com.todo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task {
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private int id;
    private String title;
    private String description;
    private LocalDate dueDate; // optional
    private boolean completed;

    public Task(int id, String title, String description, LocalDate dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isCompleted() { return completed; }

    public void setCompleted(boolean completed) { this.completed = completed; }

    public String toCsvLine() {
        String dd = (dueDate == null) ? "" : dueDate.format(DF);
        return id + "," + escape(title) + "," + escape(description) + "," + dd + "," + completed;
    }

    public static Task fromCsvLine(String line) {
        // naive CSV parsing assuming escaped commas are replaced by semi-colon; keep simple
        String[] parts = line.split(",", 5);
        try {
            int id = Integer.parseInt(parts[0]);
            String title = unescape(parts[1]);
            String desc = unescape(parts.length>2?parts[2]:"");
            String dd = parts.length>3?parts[3]:"";
            boolean completed = parts.length>4?Boolean.parseBoolean(parts[4]):false;
            LocalDate d = dd.isBlank() ? null : LocalDate.parse(dd, DF);
            return new Task(id, title, desc, d, completed);
        } catch (Exception e) {
            return null;
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace(",", ";"); // keep simple
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace(";", ",");
    }

    @Override
    public String toString() {
        String dd = (dueDate == null) ? "No due date" : dueDate.format(DF);
        return String.format("[%d] %s | %s | Due: %s | %s", id, title, description.isBlank()? "-" : description, dd, completed? "Done":"Pending");
    }
}

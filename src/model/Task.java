package model;

import java.time.LocalDate;
import java.util.UUID;

public class Task {
    private String id;
    private String title;
    private boolean isUrgent;
    private boolean isImportant;
    private boolean isCompleted;
    private LocalDate dueDate;

    // Constructor for new tasks
    public Task(String title, boolean isUrgent, boolean isImportant, LocalDate dueDate) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.title = title;
        this.isUrgent = isUrgent;
        this.isImportant = isImportant;
        this.isCompleted = false;
        this.dueDate = dueDate;
    }

    // Constructor for loading from file (with backward compatibility)
    public Task(String id, String title, boolean isUrgent, boolean isImportant, boolean isCompleted, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.isUrgent = isUrgent;
        this.isImportant = isImportant;
        this.isCompleted = isCompleted;
        this.dueDate = dueDate;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isUrgent() { return isUrgent; }
    public boolean isImportant() { return isImportant; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public LocalDate getDueDate() { return dueDate; }

    public String toCSV() {
        return String.join(",", id, title, String.valueOf(isUrgent), String.valueOf(isImportant), String.valueOf(isCompleted), dueDate.toString());
    }

    @Override
    public String toString() {
        String status = isCompleted ? "[DONE] " : "";
        return status + title + " (Due: " + dueDate + ")";
    }
}
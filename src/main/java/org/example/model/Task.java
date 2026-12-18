package org.example.model;

public class Task {

    private int taskId;
    private String title;
    private String description;
    private String status;

    // Constructor for creating a new task
    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.status = "PENDING";
    }

    // Constructor for retrieving a task from database
    public Task(int taskId, String title,
                String description, String status) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void markAsCompleted() {
        this.status = "COMPLETED";
    }
}
package org.example.model;

/**
 * Represents a task with its identifier, title, description, and status.
 */
public class Task {

    private int taskId;
    private String title;
    private String description;
    private String status;

    /**
     * Creates a new task with the default status PENDING.
     *
     * @param title the task title
     * @param description the task description
     */
    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.status = "PENDING";
    }

    /**
     * Creates a task using existing database values.
     *
     * @param taskId the task identifier
     * @param title the task title
     * @param description the task description
     * @param status the task status
     */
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

    /**
     * Updates the task status to COMPLETED.
     */
    public void markAsCompleted() {
        this.status = "COMPLETED";
    }
}
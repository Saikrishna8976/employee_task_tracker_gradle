package org.example.service;

import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.util.MessageUtil;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Handles task management operations and business validations.
 */
public class TaskService {

    private final TaskRepository repository;

    /**
     * Initializes the task service with the given repository.
     *
     * @param repository the task repository
     * @throws NullPointerException if the repository is null
     */
    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(
                repository,
                "TaskRepository cannot be null"
        );
    }

    /**
     * Validates and creates a new task.
     *
     * @param title the task title
     * @param description the task description
     * @return the saved task
     * @throws IllegalArgumentException if the title or description is invalid
     */
    public Task addTask(String title, String description) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    MessageUtil.get("task.title.empty")
            );
        }

        if (title.trim().length() > 255) {
            throw new IllegalArgumentException(
                    MessageUtil.get("task.title.tooLong")
            );
        }

        if (description != null && description.length() > 1000) {
            throw new IllegalArgumentException(
                    MessageUtil.get("task.description.tooLong")
            );
        }

        Task task = new Task(
                title.trim(),
                description
        );

        return repository.save(task);
    }

    /**
     * Retrieves all tasks.
     *
     * @return the list of tasks
     */
    public List<Task> viewAllTasks() {
        return repository.findAll();
    }

    /**
     * Retrieves a task by its ID.
     *
     * @param taskId the task identifier
     * @return an Optional containing the task, or empty if not found
     * @throws IllegalArgumentException if the task ID is invalid
     */
    public Optional<Task> findTaskById(int taskId) {

        validateTaskId(taskId);

        return repository.findById(taskId);
    }

    /**
     * Marks an existing task as completed.
     *
     * @param taskId the task identifier
     * @return true if updated, otherwise false
     * @throws IllegalArgumentException if the task ID is invalid
     * @throws IllegalStateException if the task is already completed
     */
    public boolean markTaskAsCompleted(int taskId) {

        validateTaskId(taskId);

        Optional<Task> optionalTask = repository.findById(taskId);

        if (optionalTask.isEmpty()) {
            return false;
        }

        Task task = optionalTask.get();

        if (task.getStatus().equals("COMPLETED")) {
            throw new IllegalStateException(
                    MessageUtil.get("task.alreadyCompleted")
            );
        }

        task.markAsCompleted();

        return repository.update(task);
    }

    /**
     * Deletes a task by its ID.
     *
     * @param taskId the task identifier
     * @return true if deleted, otherwise false
     * @throws IllegalArgumentException if the task ID is invalid
     */
    public boolean deleteTask(int taskId) {

        validateTaskId(taskId);

        return repository.deleteById(taskId);
    }

    /**
     * Validates that the task ID is positive.
     *
     * @param taskId the task identifier
     * @throws IllegalArgumentException if the task ID is zero or negative
     */
    private void validateTaskId(int taskId) {

        if (taskId <= 0) {
            throw new IllegalArgumentException(
                    MessageUtil.get("task.id.invalid")
            );
        }
    }
}
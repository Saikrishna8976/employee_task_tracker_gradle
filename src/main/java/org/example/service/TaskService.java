package org.example.service;

import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.util.MessageUtil;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(
                repository,
                "TaskRepository cannot be null"
        );
    }

    // CREATE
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

    // READ ALL
    public List<Task> viewAllTasks() {
        return repository.findAll();
    }

    // READ BY ID
    public Optional<Task> findTaskById(int taskId) {

        validateTaskId(taskId);

        return repository.findById(taskId);
    }

    // UPDATE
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

    // DELETE
    public boolean deleteTask(int taskId) {

        validateTaskId(taskId);

        return repository.deleteById(taskId);
    }

    // COMMON VALIDATION
    private void validateTaskId(int taskId) {

        if (taskId <= 0) {
            throw new IllegalArgumentException(
                    MessageUtil.get("task.id.invalid")
            );
        }
    }
}
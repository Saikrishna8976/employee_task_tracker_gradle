package org.example.repository;

import org.example.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Defines CRUD operations for managing tasks.
 */
public interface TaskRepository {

    /**
     * Saves a new task.
     *
     * @param task the task to save
     * @return the saved task
     */
    Task save(Task task);

    /**
     * Retrieves all tasks.
     *
     * @return the list of tasks
     */
    List<Task> findAll();

    /**
     * Retrieves a task by its ID.
     *
     * @param taskId the task identifier
     * @return an Optional containing the task, or empty if not found
     */
    Optional<Task> findById(int taskId);

    /**
     * Updates an existing task.
     *
     * @param task the task to update
     * @return true if updated, otherwise false
     */
    boolean update(Task task);

    /**
     * Deletes a task by its ID.
     *
     * @param taskId the task identifier
     * @return true if deleted, otherwise false
     */
    boolean deleteById(int taskId);
}
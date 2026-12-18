package org.example.repository;

import org.example.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    // CREATE
    Task save(Task task);

    // READ ALL
    List<Task> findAll();

    // READ BY ID
    Optional<Task> findById(int taskId);

    // UPDATE
    boolean update(Task task);

    // DELETE
    boolean deleteById(int taskId);
}
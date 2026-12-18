package org.example.repository;

import org.example.database.DatabaseManager;
import org.example.model.Task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests JDBC-based task repository operations.
 */
class JdbcTaskRepositoryTest {

    private TaskRepository repository;

    /**
     * Initializes the database and resets task data before each test.
     *
     * @throws SQLException if the database reset fails
     */
    @BeforeEach
    void setUp() throws SQLException {

        DatabaseManager.initializeDatabase();

        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("TRUNCATE TABLE tasks RESTART IDENTITY");
        }

        repository = new JdbcTaskRepository();
    }

    @Test
    void shouldSaveTaskSuccessfully() {

        Task task = new Task(
                "Learn JDBC",
                "Practice database operations"
        );

        Task savedTask = repository.save(task);

        assertEquals(1, savedTask.getTaskId());

        assertEquals("Learn JDBC", savedTask.getTitle());

        assertEquals("PENDING", savedTask.getStatus());

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRetrieveAllTasks() {

        repository.save(
                new Task("Learn Java", "Practice OOP")
        );

        repository.save(
                new Task("Learn Gradle", "Practice builds")
        );

        repository.save(
                new Task("Learn SQL", "Practice queries")
        );

        List<Task> tasks = repository.findAll();

        assertEquals(3, tasks.size());

        assertEquals("Learn Java", tasks.get(0).getTitle());

        assertEquals("Learn Gradle", tasks.get(1).getTitle());

        assertEquals("Learn SQL", tasks.get(2).getTitle());
    }

    @Test
    void shouldFindTaskById() {

        Task savedTask = repository.save(
                new Task("Learn Java", "Practice OOP")
        );

        Optional<Task> result =
                repository.findById(savedTask.getTaskId());

        assertTrue(result.isPresent());

        assertEquals(
                savedTask.getTaskId(),
                result.get().getTaskId()
        );

        assertEquals(
                "Learn Java",
                result.get().getTitle()
        );

        assertEquals(
                "PENDING",
                result.get().getStatus()
        );
    }

    @Test
    void shouldReturnEmptyForNonexistentTask() {

        Optional<Task> result = repository.findById(999);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUpdateTaskStatus() {

        Task savedTask = repository.save(
                new Task("Learn Gradle", "Practice builds")
        );

        savedTask.markAsCompleted();

        boolean updated = repository.update(savedTask);

        assertTrue(updated);

        Task updatedTask = repository
                .findById(savedTask.getTaskId())
                .orElseThrow();

        assertEquals(
                "COMPLETED",
                updatedTask.getStatus()
        );
    }

    @Test
    void shouldDeleteTask() {

        Task savedTask = repository.save(
                new Task("Attend Meeting", "Team discussion")
        );

        boolean deleted =
                repository.deleteById(savedTask.getTaskId());

        assertTrue(deleted);

        assertTrue(
                repository.findById(savedTask.getTaskId()).isEmpty()
        );
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentTask() {

        boolean deleted = repository.deleteById(999);

        assertFalse(deleted);
    }

    @Test
    void shouldReturnFalseWhenUpdatingNonexistentTask() {

        Task nonexistentTask = new Task(
                999,
                "Unknown Task",
                "",
                "COMPLETED"
        );

        boolean updated = repository.update(nonexistentTask);

        assertFalse(updated);
    }

    @Test
    void shouldNotReuseDeletedTaskId() {

        Task firstTask = repository.save(
                new Task("Task One", "")
        );

        Task secondTask = repository.save(
                new Task("Task Two", "")
        );

        repository.deleteById(firstTask.getTaskId());

        Task thirdTask = repository.save(
                new Task("Task Three", "")
        );

        assertEquals(1, firstTask.getTaskId());

        assertEquals(2, secondTask.getTaskId());

        assertEquals(3, thirdTask.getTaskId());
    }
}
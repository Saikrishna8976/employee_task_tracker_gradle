package org.example.service;

import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.util.MessageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private TaskService taskService;
    private FakeTaskRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FakeTaskRepository();
        taskService = new TaskService(repository);
    }

    // TEST 1: Add valid task
    @Test
    void shouldAddTaskSuccessfully() {

        Task savedTask = taskService.addTask(
                "Learn JUnit",
                "Practice unit testing"
        );

        assertEquals(1, savedTask.getTaskId());
        assertEquals("Learn JUnit", savedTask.getTitle());
        assertEquals("PENDING", savedTask.getStatus());
        assertEquals(1, taskService.viewAllTasks().size());
    }

    // TEST 2: Reject empty title
    @Test
    void shouldRejectEmptyTaskTitle() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.addTask("", "Invalid task")
        );

        assertEquals(
                MessageUtil.get("task.title.empty"),
                exception.getMessage()
        );

        assertTrue(taskService.viewAllTasks().isEmpty());
    }

    // TEST 3: Complete existing task
    @Test
    void shouldMarkTaskAsCompleted() {

        Task task = taskService.addTask(
                "Learn JUnit",
                "Practice testing"
        );

        boolean completed =
                taskService.markTaskAsCompleted(task.getTaskId());

        assertTrue(completed);

        Task updatedTask = taskService
                .findTaskById(task.getTaskId())
                .orElseThrow();

        assertEquals("COMPLETED", updatedTask.getStatus());
    }

    // TEST 4: Reject already completed task
    @Test
    void shouldRejectAlreadyCompletedTask() {

        Task task = taskService.addTask(
                "Learn Gradle",
                "Practice builds"
        );

        taskService.markTaskAsCompleted(task.getTaskId());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> taskService.markTaskAsCompleted(task.getTaskId())
        );

        assertEquals(
                MessageUtil.get("task.alreadyCompleted"),
                exception.getMessage()
        );
    }

    // TEST 5: Complete nonexistent task
    @Test
    void shouldReturnFalseWhenCompletingNonexistentTask() {

        boolean completed = taskService.markTaskAsCompleted(999);

        assertFalse(completed);
    }

    // TEST 6: Delete existing task
    @Test
    void shouldDeleteExistingTask() {

        Task task = taskService.addTask(
                "Attend Meeting",
                "Team discussion"
        );

        boolean deleted = taskService.deleteTask(task.getTaskId());

        assertTrue(deleted);

        assertTrue(
                taskService.findTaskById(task.getTaskId()).isEmpty()
        );
    }

    // TEST 7: Delete nonexistent task
    @Test
    void shouldReturnFalseWhenDeletingNonexistentTask() {

        boolean deleted = taskService.deleteTask(999);

        assertFalse(deleted);
    }

    // TEST 8: Reject invalid task IDs
    @Test
    void shouldRejectInvalidTaskId() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.markTaskAsCompleted(-1)
        );

        assertEquals(
                MessageUtil.get("task.id.invalid"),
                exception.getMessage()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.deleteTask(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.findTaskById(-5)
        );
    }

    // Fake Repository for unit testing
    private static class FakeTaskRepository implements TaskRepository {

        private final List<Task> tasks = new ArrayList<>();

        private int nextId = 1;

        @Override
        public Task save(Task task) {

            Task savedTask = new Task(
                    nextId++,
                    task.getTitle(),
                    task.getDescription(),
                    task.getStatus()
            );

            tasks.add(savedTask);

            return savedTask;
        }

        @Override
        public List<Task> findAll() {
            return new ArrayList<>(tasks);
        }

        @Override
        public Optional<Task> findById(int taskId) {

            return tasks.stream()
                    .filter(task -> task.getTaskId() == taskId)
                    .findFirst();
        }

        @Override
        public boolean update(Task task) {

            for (int i = 0; i < tasks.size(); i++) {

                if (tasks.get(i).getTaskId() == task.getTaskId()) {

                    tasks.set(i, new Task(
                            task.getTaskId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus()
                    ));

                    return true;
                }
            }

            return false;
        }

        @Override
        public boolean deleteById(int taskId) {

            return tasks.removeIf(task ->
                    task.getTaskId() == taskId
            );
        }
    }
}
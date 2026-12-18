package org.example;

import org.example.model.Task;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests task initialization and status transitions.
 */
class TaskTest {

    @Test
    void newTaskShouldHavePendingStatus() {

        Task task = new Task(
                "Learn JUnit",
                "Practice automated testing"
        );

        assertEquals("PENDING", task.getStatus());
    }

    @Test
    void completedTaskShouldHaveCompletedStatus() {

        Task task = new Task(
                "Learn Java",
                "Practice OOP"
        );

        task.markAsCompleted();

        assertEquals("COMPLETED", task.getStatus());
    }
}
package org.example.repository;

import org.example.database.DatabaseManager;
import org.example.model.Task;
import org.example.util.MessageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implements task CRUD operations using JDBC.
 */
public class JdbcTaskRepository implements TaskRepository {

    /**
     * Saves a new task to the database.
     *
     * @param task the task to save
     * @return the saved task with its generated ID
     * @throws IllegalStateException if saving fails
     */
    @Override
    public Task save(Task task) {

        String sql = """
                INSERT INTO tasks (title, description, status)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getStatus());

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected != 1) {
                throw new IllegalStateException(
                        MessageUtil.get("database.save.failed")
                );
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {

                    int generatedId = generatedKeys.getInt(1);

                    return new Task(
                            generatedId,
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus()
                    );
                }

                throw new IllegalStateException(
                        MessageUtil.get("database.save.failed")
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    MessageUtil.get("database.save.failed"),
                    e
            );
        }
    }

    /**
     * Retrieves all tasks ordered by task ID.
     *
     * @return the list of tasks
     * @throws IllegalStateException if retrieval fails
     */
    @Override
    public List<Task> findAll() {

        List<Task> tasks = new ArrayList<>();

        String sql = """
                SELECT task_id, title, description, status
                FROM tasks
                ORDER BY task_id
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tasks.add(mapResultSetToTask(resultSet));
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    MessageUtil.get("database.read.failed"),
                    e
            );
        }

        return tasks;
    }

    /**
     * Retrieves a task by its ID.
     *
     * @param taskId the task identifier
     * @return an Optional containing the task, or empty if not found
     * @throws IllegalStateException if retrieval fails
     */
    @Override
    public Optional<Task> findById(int taskId) {

        String sql = """
                SELECT task_id, title, description, status
                FROM tasks
                WHERE task_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapResultSetToTask(resultSet));
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    MessageUtil.get("database.read.failed"),
                    e
            );
        }

        return Optional.empty();
    }

    /**
     * Updates the status of an existing task.
     *
     * @param task the task containing the updated status
     * @return true if the task is updated, otherwise false
     * @throws IllegalStateException if the update fails
     */
    @Override
    public boolean update(Task task) {

        String sql = """
                UPDATE tasks
                SET status = ?
                WHERE task_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getStatus());
            statement.setInt(2, task.getTaskId());

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    MessageUtil.get("database.update.failed"),
                    e
            );
        }
    }

    /**
     * Deletes a task by its ID.
     *
     * @param taskId the task identifier
     * @return true if the task is deleted, otherwise false
     * @throws IllegalStateException if deletion fails
     */
    @Override
    public boolean deleteById(int taskId) {

        String sql = """
                DELETE FROM tasks
                WHERE task_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    MessageUtil.get("database.delete.failed"),
                    e
            );
        }
    }

    /**
     * Maps the current result set row to a Task object.
     *
     * @param resultSet the database result set
     * @return the mapped task
     * @throws SQLException if reading the result set fails
     */
    private Task mapResultSetToTask(ResultSet resultSet)
            throws SQLException {

        return new Task(
                resultSet.getInt("task_id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("status")
        );
    }
}
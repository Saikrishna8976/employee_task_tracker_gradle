package org.example;

import org.example.database.DatabaseManager;
import org.example.model.Task;
import org.example.repository.JdbcTaskRepository;
import org.example.repository.TaskRepository;
import org.example.service.TaskService;
import org.example.util.MessageUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the console-based task management application.
 */
public class Main {

    private static final int ADD_TASK = 1;
    private static final int VIEW_TASKS = 2;
    private static final int COMPLETE_TASK = 3;
    private static final int DELETE_TASK = 4;
    private static final int EXIT = 5;

    /**
     * Initializes the database and starts the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        try {
            DatabaseManager.initializeDatabase();

            TaskRepository repository = new JdbcTaskRepository();
            TaskService taskService = new TaskService(repository);

            try (Scanner scanner = new Scanner(System.in)) {
                runApplication(scanner, taskService);
            }

        } catch (IllegalStateException e) {
            System.out.println(
                    MessageUtil.get("app.error") + " " + e.getMessage()
            );
        }
    }

    /**
     * Runs the application menu and processes user choices.
     *
     * @param scanner the input scanner
     * @param taskService the task service
     */
    private static void runApplication(
            Scanner scanner,
            TaskService taskService) {

        boolean isRunning = true;

        while (isRunning) {

            displayMenu();

            if (!scanner.hasNextLine()) {
                System.out.println(
                        MessageUtil.get("app.input.closed")
                );
                break;
            }

            String input = scanner.nextLine();

            try {
                int choice = Integer.parseInt(input.trim());

                switch (choice) {

                    case ADD_TASK:
                        addTask(scanner, taskService);
                        break;

                    case VIEW_TASKS:
                        viewTasks(taskService);
                        break;

                    case COMPLETE_TASK:
                        completeTask(scanner, taskService);
                        break;

                    case DELETE_TASK:
                        deleteTask(scanner, taskService);
                        break;

                    case EXIT:
                        isRunning = false;
                        System.out.println(
                                MessageUtil.get("app.exit")
                        );
                        break;

                    default:
                        System.out.println(
                                MessageUtil.get("menu.invalid.option")
                        );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        MessageUtil.get("menu.invalid.input")
                );

            } catch (IllegalArgumentException | IllegalStateException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    private static void displayMenu() {

        System.out.println(
                "\n" + MessageUtil.get("app.title")
        );

        System.out.println(MessageUtil.get("menu.add"));
        System.out.println(MessageUtil.get("menu.view"));
        System.out.println(MessageUtil.get("menu.complete"));
        System.out.println(MessageUtil.get("menu.delete"));
        System.out.println(MessageUtil.get("menu.exit"));

        System.out.print(
                MessageUtil.get("menu.prompt") + " "
        );
    }

    /**
     * Reads task details and creates a new task.
     *
     * @param scanner the input scanner
     * @param taskService the task service
     */
    private static void addTask(
            Scanner scanner,
            TaskService taskService) {

        String title = readInput(
                scanner,
                MessageUtil.get("task.title.prompt")
        );

        String description = readInput(
                scanner,
                MessageUtil.get("task.description.prompt")
        );

        Task savedTask = taskService.addTask(title, description);

        System.out.println(
                MessageUtil.get("task.add.success")
        );

        System.out.println(
                MessageUtil.get("task.id.label") + " "
                        + savedTask.getTaskId()
        );
    }

    /**
     * Retrieves and displays all tasks.
     *
     * @param taskService the task service
     */
    private static void viewTasks(TaskService taskService) {

        List<Task> tasks = taskService.viewAllTasks();

        if (tasks.isEmpty()) {

            System.out.println(
                    MessageUtil.get("task.none")
            );

            return;
        }

        System.out.println(
                "\n" + MessageUtil.get("task.list.header")
        );

        for (Task task : tasks) {

            System.out.println(
                    MessageUtil.get("task.id.label") + " "
                            + task.getTaskId()
            );

            System.out.println(
                    MessageUtil.get("task.title.label") + " "
                            + task.getTitle()
            );

            String description = task.getDescription();

            if (description == null || description.isBlank()) {
                description = MessageUtil.get("task.description.empty");
            }

            System.out.println(
                    MessageUtil.get("task.description.label") + " "
                            + description
            );

            System.out.println(
                    MessageUtil.get("task.status.label") + " "
                            + task.getStatus()
            );

            System.out.println(
                    MessageUtil.get("task.separator")
            );
        }
    }

    /**
     * Marks the selected task as completed.
     *
     * @param scanner the input scanner
     * @param taskService the task service
     */
    private static void completeTask(
            Scanner scanner,
            TaskService taskService) {

        int taskId = readTaskId(scanner);

        boolean completed = taskService.markTaskAsCompleted(taskId);

        if (completed) {

            System.out.println(
                    MessageUtil.get("task.complete.success")
            );

        } else {

            System.out.println(
                    MessageUtil.get("task.notFound")
            );
        }
    }

    /**
     * Deletes the selected task.
     *
     * @param scanner the input scanner
     * @param taskService the task service
     */
    private static void deleteTask(
            Scanner scanner,
            TaskService taskService) {

        int taskId = readTaskId(scanner);

        boolean deleted = taskService.deleteTask(taskId);

        if (deleted) {

            System.out.println(
                    MessageUtil.get("task.delete.success")
            );

        } else {

            System.out.println(
                    MessageUtil.get("task.notFound")
            );
        }
    }

    /**
     * Reads and parses the task ID entered by the user.
     *
     * @param scanner the input scanner
     * @return the entered task ID
     * @throws NumberFormatException if the input is not a valid integer
     */
    private static int readTaskId(Scanner scanner) {

        String input = readInput(
                scanner,
                MessageUtil.get("task.id.prompt")
        );

        return Integer.parseInt(input.trim());
    }

    /**
     * Displays a prompt and reads user input.
     *
     * @param scanner the input scanner
     * @param prompt the message displayed to the user
     * @return the entered input
     * @throws IllegalStateException if input is unavailable
     */
    private static String readInput(
            Scanner scanner,
            String prompt) {

        System.out.print(prompt + " ");

        if (!scanner.hasNextLine()) {
            throw new IllegalStateException(
                    MessageUtil.get("app.input.closed")
            );
        }

        return scanner.nextLine();
    }
}
package com.todo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "data/tasks.csv";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TaskManager tm = new TaskManager(DATA_FILE);

        while (true) {
            showMenu();
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> listTasks(tm);
                case "2" -> addTask(sc, tm);
                case "3" -> markDone(sc, tm);
                case "4" -> deleteTask(sc, tm);
                case "5" -> listPending(tm);
                case "6" -> filterByDate(sc, tm);
                case "0" -> { System.out.println("Exiting. Goodbye!"); sc.close(); return; }
                default -> System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("=== To-Do Task Manager ===");
        System.out.println("1. List all tasks");
        System.out.println("2. Add new task");
        System.out.println("3. Mark task as done");
        System.out.println("4. Delete task");
        System.out.println("5. List pending tasks");
        System.out.println("6. Filter by due date (yyyy-MM-dd)");
        System.out.println("0. Exit");
    }

    private static void listTasks(TaskManager tm) {
        List<Task> all = tm.listAll();
        if (all.isEmpty()) System.out.println("No tasks found.");
        else all.forEach(t -> System.out.println(t));
    }

    private static void addTask(Scanner sc, TaskManager tm) {
        System.out.print("Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Description (optional): ");
        String desc = sc.nextLine().trim();
        System.out.print("Due date (yyyy-MM-dd) or leave empty: ");
        String d = sc.nextLine().trim();
        LocalDate date = null;
        if (!d.isBlank()) {
            try { date = LocalDate.parse(d); }
            catch (DateTimeParseException e) { System.out.println("Invalid date. Skipping due date."); }
        }
        Task t = tm.addTask(title, desc, date);
        System.out.println("Added: " + t);
    }

    private static void markDone(Scanner sc, TaskManager tm) {
        System.out.print("Enter task id to mark done: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (tm.markDone(id)) System.out.println("Marked done.");
            else System.out.println("Task not found.");
        } catch (NumberFormatException e) { System.out.println("Invalid id."); }
    }

    private static void deleteTask(Scanner sc, TaskManager tm) {
        System.out.print("Enter task id to delete: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (tm.delete(id)) System.out.println("Deleted.");
            else System.out.println("Task not found.");
        } catch (NumberFormatException e) { System.out.println("Invalid id."); }
    }

    private static void listPending(TaskManager tm) {
        List<Task> pending = tm.filterPending();
        if (pending.isEmpty()) System.out.println("No pending tasks.");
        else pending.forEach(System.out::println);
    }

    private static void filterByDate(Scanner sc, TaskManager tm) {
        System.out.print("Enter date (yyyy-MM-dd): ");
        String d = sc.nextLine().trim();
        try {
            var date = java.time.LocalDate.parse(d);
            var list = tm.filterByDueDate(date);
            if (list.isEmpty()) System.out.println("No tasks for that date.");
            else list.forEach(System.out::println);
        } catch (DateTimeParseException e) { System.out.println("Invalid date format."); }
    }
}

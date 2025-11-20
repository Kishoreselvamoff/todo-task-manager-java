package com.todo;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    private Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;
    private final Path storage;

    public TaskManager(String storagePath) {
        this.storage = Paths.get(storagePath);
        load();
    }

    public List<Task> listAll() {
        return new ArrayList<>(tasks.values());
    }

    public Task addTask(String title, String description, LocalDate dueDate) {
        Task t = new Task(nextId++, title, description, dueDate, false);
        tasks.put(t.getId(), t);
        save();
        return t;
    }

    public boolean markDone(int id) {
        Task t = tasks.get(id);
        if (t == null) return false;
        t.setCompleted(true);
        save();
        return true;
    }

    public boolean delete(int id) {
        if (tasks.remove(id) != null) { save(); return true; }
        return false;
    }

    public List<Task> filterPending() {
        return tasks.values().stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
    }

    public List<Task> filterByDueDate(LocalDate date) {
        return tasks.values().stream().filter(t -> date.equals(t.getDueDate())).collect(Collectors.toList());
    }

    private void load() {
        if (!Files.exists(storage)) {
            try {
                Files.createDirectories(storage.getParent());
                Files.createFile(storage);
            } catch (IOException ignored) {}
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(storage)) {
            String line;
            while ((line = br.readLine()) != null) {
                Task t = Task.fromCsvLine(line);
                if (t != null) {
                    tasks.put(t.getId(), t);
                    nextId = Math.max(nextId, t.getId() + 1);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
        }
    }

    private void save() {
        try (BufferedWriter bw = Files.newBufferedWriter(storage, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Task t: tasks.values()) {
                bw.write(t.toCsvLine());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }
}

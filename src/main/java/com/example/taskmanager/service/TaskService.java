package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskPriority;
import com.example.taskmanager.model.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final ConcurrentHashMap<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Task> getAllTasks() {
        return List.copyOf(tasks.values());
    }

    public Task getTaskById(Long id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + id);
        }
        return task;
    }

    public Task createTask(String title, String description, TaskPriority priority) {
        Long id = idGenerator.getAndIncrement();

        Task task = new Task(
                id,
                title,
                description,
                TaskStatus.NEW,
                priority,
                LocalDateTime.now()
        );

        tasks.put(id, task);
        return task;
    }

    public Task updateTask(Long id, String title, String description) {
        Task task = getTaskById(id);
        task.setTitle(title);
        task.setDescription(description);
        return task;
    }

    public void deleteTask(Long id) {
        if (tasks.remove(id) == null) {
            throw new IllegalArgumentException("Task not found: " + id);
        }
    }

    public Task updateStatus(Long id, TaskStatus status) {
        Task task = getTaskById(id);
        task.setStatus(status);
        return task;
    }

    public Task updatePriority(Long id, TaskPriority priority) {
        Task task = getTaskById(id);
        task.setPriority(priority);
        return task;
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        return tasks.values().stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }
}
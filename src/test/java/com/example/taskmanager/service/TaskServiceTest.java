package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskPriority;
import com.example.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
    }

    @Test
    void createTaskShouldCreateNewTask() {
        Task task = taskService.createTask(
                "Test task",
                "Test description",
                TaskPriority.NORMAL
        );

        assertNotNull(task);
        assertEquals(1L, task.getId());
        assertEquals("Test task", task.getTitle());
        assertEquals("Test description", task.getDescription());
        assertEquals(TaskStatus.NEW, task.getStatus());
        assertEquals(TaskPriority.NORMAL, task.getPriority());
    }

    @Test
    void getAllTasksShouldReturnAllTasks() {
        taskService.createTask("Task 1", "Description 1", TaskPriority.LOW);
        taskService.createTask("Task 2", "Description 2", TaskPriority.HIGH);

        List<Task> tasks = taskService.getAllTasks();

        assertEquals(2, tasks.size());
    }

    @Test
    void getTaskByIdShouldReturnTask() {
        Task created = taskService.createTask(
                "Task",
                "Description",
                TaskPriority.HIGH
        );

        Task found = taskService.getTaskById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Task", found.getTitle());
    }

    @Test
    void getTaskByIdShouldThrowExceptionForMissingTask() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.getTaskById(999L)
        );
    }

    @Test
    void updateTaskShouldChangeTitleAndDescription() {
        Task task = taskService.createTask(
                "Old title",
                "Old description",
                TaskPriority.LOW
        );

        Task updated = taskService.updateTask(
                task.getId(),
                "New title",
                "New description"
        );

        assertEquals("New title", updated.getTitle());
        assertEquals("New description", updated.getDescription());
    }

    @Test
    void deleteTaskShouldRemoveTask() {
        Task task = taskService.createTask(
                "Task",
                "Description",
                TaskPriority.LOW
        );

        taskService.deleteTask(task.getId());

        assertTrue(taskService.getAllTasks().isEmpty());
    }

    @Test
    void deleteTaskShouldThrowExceptionForMissingTask() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.deleteTask(999L)
        );
    }

    @Test
    void updateStatusShouldChangeTaskStatus() {
        Task task = taskService.createTask(
                "Task",
                "Description",
                TaskPriority.NORMAL
        );

        Task updated = taskService.updateStatus(
                task.getId(),
                TaskStatus.IN_PROGRESS
        );

        assertEquals(TaskStatus.IN_PROGRESS, updated.getStatus());
    }

    @Test
    void updatePriorityShouldChangeTaskPriority() {
        Task task = taskService.createTask(
                "Task",
                "Description",
                TaskPriority.LOW
        );

        Task updated = taskService.updatePriority(
                task.getId(),
                TaskPriority.HIGH
        );

        assertEquals(TaskPriority.HIGH, updated.getPriority());
    }

    @Test
    void getTasksByStatusShouldReturnOnlyMatchingTasks() {
        taskService.createTask("Task 1", "Description 1", TaskPriority.LOW);

        Task second = taskService.createTask(
                "Task 2",
                "Description 2",
                TaskPriority.HIGH
        );

        taskService.updateStatus(second.getId(), TaskStatus.IN_PROGRESS);

        List<Task> result = taskService.getTasksByStatus(
                TaskStatus.IN_PROGRESS
        );

        assertEquals(1, result.size());
        assertEquals(second.getId(), result.get(0).getId());
    }
}
package com.example.taskmanager.dto;

import com.example.taskmanager.model.TaskPriority;

public class UpdateTaskPriorityRequest {

    private TaskPriority priority;

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }
}
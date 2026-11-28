package com.example.springdemo.dto;

import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;
import com.example.springdemo.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateTaskRequest(
        @NotBlank String title,
        String description,
        @NotNull TaskStatus status,
        @NotNull TaskPriority priority,
        LocalDateTime dueDate
) {}

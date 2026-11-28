package com.example.springdemo.dto;

import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(Long id, String title, String description,
                           TaskStatus status, TaskPriority priority,
                           LocalDateTime dueDate, String userName) {
}

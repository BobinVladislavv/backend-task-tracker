package com.example.springdemo.controller;

import com.example.springdemo.dto.CreateTaskRequest;
import com.example.springdemo.dto.TaskResponse;
import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;
import com.example.springdemo.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Задачи", description = "Управление задачами пользователя")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {this.taskService=taskService;}

    @Operation(summary = "Создать новую задачу", description = "Создаёт новую задачу для авторизированного пользователя")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid @RequestBody CreateTaskRequest request, Authentication authentication){
        return taskService.createTask(request, authentication.getName());
    }

    @Operation(summary = "Показать все задачи")
    @GetMapping
    public Page<TaskResponse> getAllTasks(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)Pageable pageable,
            Authentication authentication){

        return taskService.getTasks(userId, status, priority, pageable, authentication.getName(), isAdmin(authentication));
    }

    @Operation(summary = "Обновить статус задачи")
    @PatchMapping("/{taskId}/status")
    public void updateStatus(@PathVariable Long taskId, @RequestParam TaskStatus status, Authentication authentication) {
        taskService.updateStatus(taskId, status, authentication.getName(), isAdmin(authentication));
    }

    @Operation(summary = "Удалить задачу")
    @DeleteMapping("/{taskId}")
    public void deleteTask(@PathVariable Long taskId, Authentication authentication) {
        taskService.deleteTask(taskId, authentication.getName(), isAdmin(authentication));
    }

    public boolean isAdmin(Authentication authentication){
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role-> role.equals("ROLE_ADMIN"));
    }
}

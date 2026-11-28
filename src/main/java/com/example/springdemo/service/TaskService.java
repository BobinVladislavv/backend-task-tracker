package com.example.springdemo.service;

import com.example.springdemo.dto.CreateTaskRequest;
import com.example.springdemo.dto.TaskResponse;
import com.example.springdemo.entity.Task;
import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;
import com.example.springdemo.entity.User;
import com.example.springdemo.exception.TaskNotFoundException;
import com.example.springdemo.exception.UserNotFoundException;
import com.example.springdemo.repository.TaskRepository;
import com.example.springdemo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {this.taskRepository=taskRepository; this.userRepository=userRepository;}

    public TaskResponse createTask(CreateTaskRequest request, String userEmail) {
        String title = request.title();
        String description = request.description();
        TaskStatus status = request.status();
        TaskPriority priority = request.priority();
        LocalDateTime dueDate = request.dueDate();

        User user = userRepository.findByEmail(userEmail).orElseThrow(
                () -> new UserNotFoundException("User not found: " + userEmail));

        Task task = new Task(title, description, status, priority, dueDate, user);

        return mapToResponse(taskRepository.save(task));
    }

    public TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getUser().getName());
    }


    public Page<TaskResponse> getTasks(Long filterUserId, TaskStatus status, TaskPriority priority, Pageable pageable,
                                       String currentUserEmail, boolean isAdmin) {
        Long finalUserId = filterUserId;
        if(!isAdmin)
        {
            User currentUser = userRepository.findByEmail(currentUserEmail)
                    .orElseThrow(()-> new UsernameNotFoundException("User not found: "+currentUserEmail));
            finalUserId = currentUser.getId();
        }

        Specification<Task> spec = ((root, query, criteriaBuilder) -> criteriaBuilder.conjunction());
        if (finalUserId != null)
            spec = spec.and(TaskRepository.hasUserId(finalUserId));
        if (status != null)
            spec = spec.and(TaskRepository.hasStatus(status));
        if (priority != null)
            spec = spec.and(TaskRepository.hasPriority(priority));

        return taskRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    @Transactional
    public void updateStatus(Long taskId, TaskStatus newStatus, String currentUserEmail, boolean isAdmin){
        Task task =  taskRepository.findById(taskId).orElseThrow(
                () -> new TaskNotFoundException("Task not found: "+ taskId));
        checkOwnership(task, currentUserEmail, isAdmin);

        task.setStatus(newStatus);
    }
    @Transactional
    public void deleteTask(Long taskId, String currentUserEmail, boolean isAdmin){
        Task task = taskRepository.findById(taskId).orElseThrow(
                () -> new TaskNotFoundException("Task not found: "+ taskId));

        checkOwnership(task, currentUserEmail, isAdmin);

        taskRepository.delete(task);
    }

    public void checkOwnership(Task task, String currentUserEmail, boolean isAdmin){
        if(!isAdmin && !task.getUser().getEmail().equals(currentUserEmail)){
            throw new AccessDeniedException("You do not have permission to modify this task");
        }
    }
}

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    // Создание задачи: если пользователь не найден — исключение
    @Test
    void createTask_UserNotFound(){
        User user = new User("test@test.com", "Test");
        user.setId(1L);
        CreateTaskRequest task = new CreateTaskRequest("title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, LocalDateTime.now());

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                ()->taskService.createTask(task, "test@test.com"));
        assertThat(ex.getMessage()).contains("test@test.com");

        verify(taskRepository, never()).save(any());
    }

    // Создание задачи: успешный сценарий
    @Test
    void createTask_isSuccess(){
        User user = new User("test@test.com", "Test");
        user.setId(1L);
        CreateTaskRequest task = new CreateTaskRequest("title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, LocalDateTime.now());

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse created = taskService.createTask(task, "test@test.com");

        assertThat(created.title()).isEqualTo(task.title());
        assertThat(created.description()).isEqualTo(task.description());
        assertThat(created.status()).isEqualTo(task.status());
        assertThat(created.priority()).isEqualTo(task.priority());
        assertThat(created.dueDate()).isEqualTo(task.dueDate());
        assertThat(created.userName()).isEqualTo(user.getName());

        verify(taskRepository).save(any(Task.class));
    }

    // Обновление статуса - успех
    @Test
    void updateStatus_isSuccess(){
        TaskStatus newStatus = TaskStatus.DONE;
        User user = new User("test@test.com", "Test");
        user.setId(1L);
        Task task = new Task("title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, LocalDateTime.now(), user);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.updateStatus(1L, TaskStatus.DONE, "test@test.com", true);

        assertThat(task.getStatus()).isEqualTo(newStatus);

        verify(taskRepository).findById(1L);
    }

    // updateStatus — задача не найдена
    @Test
    void updateStatus_TaskNotFound(){
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        TaskNotFoundException ex = assertThrows(TaskNotFoundException.class,
                ()->taskService.updateStatus(1L, TaskStatus.DONE, "test@test.com", true));

        assertThat(ex.getMessage()).contains("1");
    }

    // deleteTask — Успех
    @Test
    void deleteTask_isSuccess(){
        User user = new User("test@test.com", "Test");
        user.setId(1L);
        Task task = new Task("title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, LocalDateTime.now(), user);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L, "test@test.com", true);

        verify(taskRepository).findById(1L);
        verify(taskRepository).delete(task);
    }

    // deleteTask — задача не найдена
    @Test
    void deleteTask_TaskNotFound(){
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        TaskNotFoundException ex = assertThrows(TaskNotFoundException.class,
                ()->taskService.deleteTask(1L, "test@test.com", true));

        assertThat(ex.getMessage()).contains("1");

        verify(taskRepository, never()).delete(any(Task.class));
    }

}

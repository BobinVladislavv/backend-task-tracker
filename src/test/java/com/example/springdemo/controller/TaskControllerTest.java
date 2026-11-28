package com.example.springdemo.controller;

import com.example.springdemo.config.JwtService;
import com.example.springdemo.dto.CreateTaskRequest;
import com.example.springdemo.dto.TaskResponse;
import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;
import com.example.springdemo.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    // (a) POST /api/tasks — успех.
    //Замокайте taskService.createTask(...) так, чтобы он возвращал TaskResponse.
    //Отправьте POST-запрос с валидным JSON (title, status, priority, userId).
    //Проверьте: статус 201 Created, $.title совпадает, $.userName совпадает.
    @WithMockUser(username = "test@example.com", roles = "USER")
    @Test
    void createTask_isSuccess() throws Exception {
        LocalDateTime dueDate = LocalDateTime.of(2026, 11, 25, 20, 0, 0);
        TaskResponse task = new TaskResponse(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, dueDate,
                "Test");

        when(taskService.createTask(any(CreateTaskRequest.class), anyString())).thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"title",
                                "description":"description",
                                "status":"TODO",
                                "priority":"HIGH",
                                "dueDate":"2026-11-25T20:00:00"
                                }"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("title"))
                .andExpect(jsonPath("$.userName").value("Test"));
    }

    //(b) GET /api/tasks — с фильтрами и пагинацией.
    //Замокайте taskService.getTasks(...) так, чтобы он возвращал Page<TaskResponse>.
    //Отправьте GET-запрос /api/tasks?userId=1&status=TODO&page=0&size=5.
    //Проверьте: статус 200 OK, $.content[0].title совпадает, $.page.totalElements равен 1
    @WithMockUser(username = "test@example.com", roles = "USER")
    @Test
    void getTasks_WithFilters() throws Exception {
        LocalDateTime dueDate = LocalDateTime.of(2026, 11, 25, 20, 0, 0);
        TaskResponse task = new TaskResponse(1L, "title", "description",
                TaskStatus.TODO, TaskPriority.HIGH, dueDate,
                "Test");
        Page<TaskResponse> taskPage = new PageImpl<>(
                List.of(task),
                PageRequest.of(0, 5),
                1);
        when(taskService.getTasks(any(), any(), any(), any(Pageable.class), anyString(), anyBoolean()))
                .thenReturn(taskPage);

        mockMvc.perform(get("/api/tasks")
                        //.param("userId", "1")
                        .param("status", "TODO")
                        .param("page", "0")
                        .param("size", "5")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("title"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    //(c) PATCH /api/tasks/{taskId}/status — успех.
    //Отправьте PATCH-запрос /api/tasks/1/status?status=DONE.
    //Проверьте: статус 200 OK.
    //Проверьте через verify, что taskService.updateStatus(1L, TaskStatus.DONE) был вызван один раз.
    @WithMockUser(username = "test@example.com", roles = "ADMIN")
    @Test
    void updateStatus_isSuccess() throws Exception {
        mockMvc.perform(patch("/api/tasks/1/status")
                        .param("status", "DONE")
                        .with(csrf())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(taskService).updateStatus(1L, TaskStatus.DONE, "test@example.com", true);
    }

    //(d) DELETE /api/tasks/{taskId} — успех.
    //Отправьте DELETE-запрос /api/tasks/1.
    //Проверьте: статус 200 OK
    //Проверьте через verify, что taskService.deleteTask(1L) был вызван один раз.
    @WithMockUser(username = "test@example.com", roles = "ADMIN")
    @Test
    void deleteTask_isSuccess() throws Exception {
        mockMvc.perform(delete("/api/tasks/1")
                        .with(csrf())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(taskService).deleteTask(1L, "test@example.com", true);
    }
}

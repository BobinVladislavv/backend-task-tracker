package com.example.springdemo;

import com.example.springdemo.entity.*;
import com.example.springdemo.repository.TaskRepository;
import com.example.springdemo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    // (a) Создание задачи и её получение с именем пользователя (E2E).
    // Создайте пользователя через userRepository.save(new User("task_test@example.com", "Иван")).
    // Сохраните его в переменную, чтобы узнать id.
    // Отправьте POST /api/tasks с валидным JSON (используйте id созданного пользователя).
    // Ожидайте 201 Created.
    // Отправьте GET /api/tasks?userId={id}.
    // Ожидайте 200 OK.
    // Проверьте, что $.content[0].title совпадает с созданной задачей, а $.content[0].userName равно "Иван".
    // (Это самое главное — проверит, что ваш @EntityGraph в репозитории работает,
    // и Hibernate не падает с LazyInitializationException при маппинге в DTO).
    @WithMockUser(username = "task_test@example.com", roles = "USER")
    @Test
    void createTaskAndGetIt() throws Exception{
        User user = new User("task_test@example.com", "Иван");
        user.setPassword("password123");
        user.setRole(UserRole.USER);
        User saved = userRepository.save(user);
        long userId = saved.getId();

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("""
                        {"title":"testTitle",
                        "description":"testDescription",
                        "status":"DONE",
                        "priority":"LOW",
                        "dueDate":"2026-11-25T20:00:00"}
                        """, userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("testTitle"))
                .andExpect(jsonPath("$.content[0].userName").value("Иван"));

    }

    //(b) Фильтрация по статусу.
    //Создайте пользователя.
    //Создайте через taskRepository.save(...) две задачи для этого пользователя: одну со статусом TODO, другую со статусом DONE.
    //Отправьте GET /api/tasks?status=TODO.
    //Ожидайте 200 OK.
    //Проверьте, что $.content содержит только одну задачу (проверьте размер массива или заголовок этой единственной задачи).
    @WithMockUser(username = "task_test@example.com", roles = "USER")
    @Test
    void filterOnStatus() throws Exception{
        User user = new User("task_test@example.com", "Иван");
        user.setPassword("password123");
        user.setRole(UserRole.USER);
        User saved = userRepository.save(user);
        LocalDateTime dueDate = LocalDateTime.of(2026, 11, 25, 20, 0, 0);
        taskRepository.save(new Task("title1", "description1", TaskStatus.TODO, TaskPriority.LOW, dueDate, saved));
        taskRepository.save(new Task("title2", "description2", TaskStatus.DONE, TaskPriority.LOW, dueDate, saved));

        mockMvc.perform(get("/api/tasks")
                        .param("status","TODO")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("title1"));

    }

    //(c) Обновление статуса.
    //Создайте пользователя и задачу через репозитории.
    //Отправьте PATCH /api/tasks/{id}/status?status=DONE.
    //Ожидайте 200 OK.
    //Достаньте задачу из taskRepository.findById(id) и проверьте через AssertJ, что её статус действительно изменился на DONE.
    // (Это проверит, что @Transactional в сервисе работает и Hibernate сделал UPDATE).
    @WithMockUser(username = "task_test@example.com", roles = "USER")
    @Test
    void statusUpdate() throws Exception{
        User user = new User("task_test@example.com", "Иван");
        user.setPassword("password123");
        user.setRole(UserRole.USER);
        User savedUser = userRepository.save(user);
        LocalDateTime dueDate = LocalDateTime.of(2026, 11, 25, 20, 0, 0);
        Task saved = taskRepository.save(new Task("title1", "description1", TaskStatus.TODO, TaskPriority.LOW, dueDate, savedUser));
        Long taskId = saved.getId();

        mockMvc.perform(patch("/api/tasks/{id}/status", taskId)
                .param("status","DONE")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        Task task = taskRepository.findById(taskId).orElseThrow();
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    //(d) Удаление задачи.
    //Создайте задачу.
    //Отправьте DELETE /api/tasks/{id}.
    //Ожидайте 200 OK (или 204).
    //Проверьте taskRepository.findById(id).isEmpty() равен true.
    @WithMockUser(username = "task_test@example.com", roles = "USER")
    @Test
    void deleteTask() throws Exception{
        User user = new User("task_test@example.com", "Иван");
        user.setPassword("password123");
        user.setRole(UserRole.USER);
        User savedUser = userRepository.save(user);
        LocalDateTime dueDate = LocalDateTime.of(2026, 11, 25, 20, 0, 0);
        Task saved = taskRepository.save(new Task("title1", "description1", TaskStatus.TODO, TaskPriority.LOW, dueDate, savedUser));
        Long taskId = saved.getId();

        mockMvc.perform(delete("/api/tasks/{id}", taskId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        assertThat(taskRepository.findById(taskId)).isEmpty();
    }

}

package com.example.springdemo;

import com.example.springdemo.entity.User;
import com.example.springdemo.entity.UserRole;
import com.example.springdemo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    //(a) POST /api/users → GET /api/users/1
    // end-to-end сценарий.
    // Создайте пользователя через HTTP, потом прочитайте его через HTTP.
    // Проверьте, что данные совпадают.
    @WithMockUser(username = "testuser@example.com", roles = "USER")
    @Test
    void createAndGetUser() throws Exception {
        String email = "integration@test.com";
        String createBody = """
    {"email":"integration@test.com","name":"Integration Test","password":"hashed_password","role":"USER"}
    """;

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value(email));
    }

    //(b) POST /api/users с дубликатом email
    // создайте пользователя, потом попробуйте создать второго с тем же email.
    // Проверьте 409 Conflict.
    @Test
    void createUserWithDuplicateEmail() throws Exception {
        String createBody = """
                {"email": "integration@test.com","name": "Integration Test","password":"hashed_password","role":"USER"}
                """;

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isConflict());
    }

    //(c) Уникальность email на уровне БД
    // попробуйте через userRepository.save(...) сохранить двух пользователей с одним email.
    // Проверьте, что второй save бросит исключение (DataIntegrityViolationException).
    @Test
    void uniqueEmailInDB(){
        String email = "integration@test.com";
        String name = "Integration Test";
        User u1 = new User(email, name);
        u1.setPassword("123456");
        u1.setRole(UserRole.USER);
        User u2 = new User(email, name+" 2");
        u2.setPassword("123456");
        u2.setRole(UserRole.USER);
        userRepository.save(u1);
        assertThatThrownBy(() -> userRepository.saveAndFlush(u2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

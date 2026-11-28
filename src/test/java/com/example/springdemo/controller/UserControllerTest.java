package com.example.springdemo.controller;

import com.example.springdemo.config.JwtService;
import com.example.springdemo.dto.UserResponse;
import com.example.springdemo.entity.UserRole;
import com.example.springdemo.exception.UserNotFoundException;
import com.example.springdemo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.security.test.context.support.WithMockUser;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    // (a) GET /api/users/1 — успех.
    // userService.findById(1L) возвращает user. Проверьте:
    //статус 200 OK;
    //$.id равен 1, $.name равен "Alice";
    //contentType = application/json.
    @WithMockUser(username = "test@example.com", roles = "USER")
    @Test
    void getUser_ReturnUser() throws Exception {
        String email = "alice@example.com";
        String name = "Alice";
        UserResponse u = new UserResponse(1L, email, name);
        when(userService.findById(1L)).thenReturn(u);

        mockMvc.perform(get("/api/users/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value(name));
    }

    //(b) GET /api/users/999 — не найден.
    // userService.findById(999L) бросает UserNotFoundException("User not found: 999"). Проверьте:
    //статус 404 Not Found;
    //$.message содержит "999".
    @WithMockUser(username = "test@example.com", roles = "ADMIN")
    @Test
    void getUser_NotFound() throws Exception {
        when(userService.findById(999L)).thenThrow(new UserNotFoundException("User not found: 999"));

        mockMvc.perform(get("/api/users/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: " + "999"));
    }

    //(c) POST /api/users — валидный запрос.
    // userService.create(...) возвращает user. Проверьте:
    //статус 201 Created;
    //$.name = "Alice";
    //что userService.create("alice@example.com", "Alice") был вызван один раз.
    @WithMockUser(username = "test@example.com", roles = "ADMIN")
    @Test
    void create_isValid() throws Exception {
        String email = "alice@example.com";
        String name = "Alice";
        String password = "123456";
        UserRole role = UserRole.USER;
        UserResponse u = new UserResponse(1L, email, name);

        when(userService.create(email, name, password, role)).thenReturn(u);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "alice@example.com", "name": "Alice", "password":"123456", "role":"USER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name));

        verify(userService).create(email, name, password, role);
    }

    //(d) POST /api/users — невалидный email.
    // Отправьте {"email": "bad", "name": "A"}. Проверьте:
    //статус 400 Bad Request;
    //userService.create(...) не был вызван (валидация отработала до контроллера).
    @WithMockUser(username = "test@example.com", roles = "ADMIN")
    @Test
    void create_isNotValidEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "bad", "name": "A", "password":"1"}
                                """))
                .andExpect(status().isBadRequest());
        verify(userService, never()).create(anyString(), anyString(), anyString(), any());
    }
}

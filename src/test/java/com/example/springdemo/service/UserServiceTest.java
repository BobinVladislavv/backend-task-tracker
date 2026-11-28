package com.example.springdemo.service;

import com.example.springdemo.dto.UserResponse;
import com.example.springdemo.entity.User;
import com.example.springdemo.entity.UserRole;
import com.example.springdemo.exception.DuplicateEmailException;
import com.example.springdemo.exception.UserNotFoundException;
import com.example.springdemo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    // (a) findById — успех.
    // userRepository.findById(1L) возвращает Optional.of(user).
    // Проверьте, что сервис возвращает этого пользователя.
    @Test
    void findById_ReturnUser(){
        User u = new User("test@example.com", "Test");
        u.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));

        UserResponse found = userService.findById(1L);

        assertThat(found.id()).isEqualTo(1L);
        assertThat(found.email()).isEqualTo("test@example.com");

        verify(userRepository).findById(1L);
    }

    //(b) findById — не найден.
    // userRepository.findById(999L) возвращает Optional.empty().
    // Проверьте, что сервис бросает UserNotFoundException с сообщением, содержащим "999".
    @Test
    void findById_UserNotFound(){
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.findById(999L));

        assertThat(ex.getMessage()).contains("999");
    }

    //(c) create — успех. findByEmail возвращает Optional.empty().
    // save возвращает сохранённого пользователя.
    // Проверьте, что create возвращает этого пользователя, и что save был вызван ровно один раз.
    @Test
    void create_isSuccess(){
        String email = "test@example.com";
        String name = "Test";
        String password = "123456";
        UserRole role = UserRole.USER;

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("hashed_password");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse u = userService.create(email, name, password, role);

        assertThat(u).isNotNull();
        assertThat(u.email()).isEqualTo(email);
        assertThat(u.name()).isEqualTo(name);

        verify(userRepository).save(any(User.class));
    }

    //(d) create — дубликат email.
    // findByEmail возвращает Optional.of(existingUser).
    // Проверьте, что сервис бросает DuplicateEmailException.
    // Проверьте, что save не был вызван вообще (используйте verify(userRepository, never()).save(any())).
    @Test
    void create_isEmailDuplicate(){
        User existingUser = new User("test@example.com", "Test");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));

        DuplicateEmailException ex = assertThrows(DuplicateEmailException.class,
                () -> userService.create("test@example.com", "newUser", "123456", UserRole.USER));

        assertThat(ex.getMessage()).contains("test@example.com");
        verify(userRepository, never()).save(existingUser);
    }
}

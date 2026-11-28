package com.example.springdemo.controller;

import com.example.springdemo.dto.CreateUserRequest;
import com.example.springdemo.dto.UserResponse;
import com.example.springdemo.entity.User;
import com.example.springdemo.repository.UserRepository;
import com.example.springdemo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Пользователи", description = "Управление пользователями")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService=userService;
    }

    @Operation(summary = "Показать всех пользователей")
    @GetMapping
    public Page<UserResponse> getAll(
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)Pageable pageable){
        return userService.findAll(pageable);
    }

    @Operation(summary = "Показать пользователя по его id")
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id){
        return userService.findById(id);
    }

    @Operation(summary = "Создать нового пользователя")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request){
        return userService.create(request.email(), request.name(), request.password(), request.role());
    }

    @Operation(summary = "Поиск по имени")
    @GetMapping("/search")
    public Page<UserResponse> findByName(@RequestParam String name,
                                         @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)Pageable pageable){
        return userService.findByName(name, pageable);
    }
}

package com.example.springdemo.dto;

import com.example.springdemo.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min=2,max=100) String name,
        @NotBlank @Size(min=6) String password,
        @NotNull UserRole role
        ) {}

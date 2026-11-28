package com.example.springdemo.service;

import com.example.springdemo.dto.UserResponse;
import com.example.springdemo.entity.User;
import com.example.springdemo.entity.UserRole;
import com.example.springdemo.exception.DuplicateEmailException;
import com.example.springdemo.exception.UserNotFoundException;
import com.example.springdemo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }

    public Page<UserResponse> findAll(Pageable pageable) {
        Page<User> userPage = userRepository.findAll(pageable);
        return userPage.map(this::mapToResponse); }

    public UserResponse findById(long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        return mapToResponse(user);
    }

    public UserResponse create(String email, String name, String password, UserRole role){
        if(userRepository.findByEmail(email).isPresent()){
            throw new DuplicateEmailException("Email already exists: " + email);
        }
        User u = new User();
        u.setEmail(email);
        u.setName(name);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(role);
        User saved = userRepository.save(u);
        return mapToResponse(saved);
    }

    public Page<UserResponse> findByName(String name, Pageable pageable){
        Page<User> users = userRepository.findByName(name, pageable);
        return users.map(this::mapToResponse);
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName());
    }
}

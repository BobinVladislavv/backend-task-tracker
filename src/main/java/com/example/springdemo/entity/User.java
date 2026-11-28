package com.example.springdemo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name="created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Task> tasks = new ArrayList<>();

    public User(String email, String name){
        this.email=email;
        this.name=name;
    }

    public User(){
    }

    public long getId() {return id;}
    public String getEmail() {return email;}
    public String getName() {return name;}
    public String getPassword() {return password;}
    public UserRole getRole() {return role;}
    public LocalDateTime getCreatedAt() {return createdAt;}

    public void setId(long id) {this.id= id;}
    public void setEmail(String email) {this.email=email;}
    public void setName(String name) {this.name=name;}
    public void setPassword(String password) {this.password=password;}
    public void setRole(UserRole role) {this.role=role;}
    @PrePersist()
    public void setCreatedAt() {this.createdAt=LocalDateTime.now();}
}

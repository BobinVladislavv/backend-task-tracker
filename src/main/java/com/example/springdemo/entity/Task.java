package com.example.springdemo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String title;

    @Column()
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority;

    @Column(name="due_date")
    private LocalDateTime dueDate;

    @Column(name="created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public Task() {}

    public Task(String title, String description, TaskStatus status,
                TaskPriority priority, LocalDateTime dueDate, User user) {
        this.title = title;
        this.description = description;
        this.status = status != null ? status : TaskStatus.TODO;
        this.priority = priority != null ? priority : TaskPriority.LOW;
        this.dueDate = dueDate;
        this.user = user;
    }

    public void setId(long id) {this.id=id;}
    public void setTitle(String title) {this.title=title;}
    public void setDescription(String description) {this.description=description;}
    public void setStatus(TaskStatus status) {this.status=status;}
    public void setPriority(TaskPriority priority) {this.priority=priority;}
    public void setDueDate(LocalDateTime dueDate) {this.dueDate=dueDate;}
    public void setUser(User user) {this.user = user;}

    public long getId() {return id;}
    public User getUser() {return user;}
    public String getTitle() {return title;}
    public String getDescription() {return description;}
    public TaskStatus getStatus() {return status;}
    public TaskPriority getPriority() {return priority;}
    public LocalDateTime getDueDate() {return dueDate;}
    public LocalDateTime getCreatedAt() {return createdAt;}

    @PrePersist()
    public void setCreatedAt() {this.createdAt=LocalDateTime.now();}



}

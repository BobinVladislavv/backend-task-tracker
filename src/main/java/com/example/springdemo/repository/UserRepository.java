package com.example.springdemo.repository;

import com.example.springdemo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByNameContainingIgnoreCase(String namePart);
    @Query("SELECT u FROM User u WHERE u.name = :name")
    Page<User> findByName(@Param("name") String name, Pageable pageable);
}

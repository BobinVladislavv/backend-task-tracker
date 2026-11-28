package com.example.springdemo.repository;

import com.example.springdemo.entity.Task;
import com.example.springdemo.entity.TaskPriority;
import com.example.springdemo.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    static Specification<Task> hasUserId(long userId){
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("user").get("id"), userId));
    }

    static Specification<Task> hasStatus(TaskStatus status){
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status));
    }
    static Specification<Task> hasPriority(TaskPriority priority){
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("priority"), priority));
    }
    @EntityGraph(attributePaths = {"user"})
    Page<Task> findAll(Specification<Task> spec, Pageable pageable);
}

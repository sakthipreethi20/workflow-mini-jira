package com.example.workflow_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workflow_backend.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByProject_IdAndAssignee_Email(
            Long projectId,
            String email
    );
    
    boolean existsByProject_IdAndAssignee_Email(
            Long projectId,
            String email
    );
    
    List<Task> findDistinctByAssignee_Email(String email);
    
    List<Task> findBySprintIdAndAssignee_Email(
            Long sprintId,
            String email
    );

    List<Task> findBySprintId(Long sprintId);

    List<Task> findByAssigneeId(Long assigneeId);

}
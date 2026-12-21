
package com.example.workflow_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workflow_backend.entity.TaskActivity;

public interface TaskActivityRepository
        extends JpaRepository<TaskActivity, Long> {

    List<TaskActivity> findByTaskIdOrderByCreatedAtDesc(Long taskId);

    List<TaskActivity> findByTaskSprintIdOrderByCreatedAtAsc(Long sprintId);
}

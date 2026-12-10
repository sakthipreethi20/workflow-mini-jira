
package com.example.workflow_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workflow_backend.entity.Sprint;
import com.example.workflow_backend.entity.SprintStatus;

public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByProjectId(Long projectId);

    boolean existsByProjectIdAndStatus(
            Long projectId,
            SprintStatus status);
}

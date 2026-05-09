package com.kd.repository;

import com.kd.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkflowExecutionRepository
        extends JpaRepository<WorkflowExecution, Long> {

    Optional<WorkflowExecution> findByExecutionId(String executionId);
}
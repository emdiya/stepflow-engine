package com.kd.repository;

import com.kd.entity.WorkflowDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowDetailRepository extends JpaRepository<WorkflowDetail, Long> {

    List<WorkflowDetail> findByWorkflowCodeAndIsActiveOrderByStepNumberAsc(
            String workflowCode,
            Boolean isActive
    );
}
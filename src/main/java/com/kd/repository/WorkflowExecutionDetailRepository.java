package com.kd.repository;

import com.kd.entity.WorkflowExecutionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowExecutionDetailRepository
        extends JpaRepository<WorkflowExecutionDetail, Long> {

    List<WorkflowExecutionDetail> findByExecutionIdOrderByStepNumberAsc(
            String executionId
    );

    List<WorkflowExecutionDetail> findByExecutionIdAndStatus(
            String executionId,
            String status
    );

    List<WorkflowExecutionDetail> findByServiceAction(
            String serviceAction
    );
}
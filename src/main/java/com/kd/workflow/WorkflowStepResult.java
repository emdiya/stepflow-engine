package com.kd.workflow;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowStepResult {

    private boolean success;

    private String errorCode;

    private String errorMessage;

    public static WorkflowStepResult success() {
        return WorkflowStepResult.builder()
                .success(true)
                .build();
    }

    public static WorkflowStepResult failed(String errorCode, String errorMessage) {
        return WorkflowStepResult.builder()
                .success(false)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }
}
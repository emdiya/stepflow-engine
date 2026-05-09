package com.kd.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class WorkflowResponse {

    private boolean success;

    private String executionId;

    private String status;

    private Integer failedStepNumber;

    private String mainStep;

    private String subStep;

    private String errorCode;

    private String errorMessage;

    private Map<String, Object> data;

    public static WorkflowResponse success(
            String executionId,
            Map<String, Object> data
    ) {
        return WorkflowResponse.builder()
                .success(true)
                .executionId(executionId)
                .status("SUCCESS")
                .data(data)
                .build();
    }

    public static WorkflowResponse failed(
            String executionId,
            Integer failedStepNumber,
            String mainStep,
            String subStep,
            String errorCode,
            String errorMessage
    ) {
        return WorkflowResponse.builder()
                .success(false)
                .executionId(executionId)
                .status("FAILED")
                .failedStepNumber(failedStepNumber)
                .mainStep(mainStep)
                .subStep(subStep)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }
}
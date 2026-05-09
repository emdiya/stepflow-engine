package com.kd.workflow;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class WorkflowContext {

    private String executionId;

    private String workflowCode;

    private Map<String, Object> requestData;

    private Map<String, Object> runtimeData;
}
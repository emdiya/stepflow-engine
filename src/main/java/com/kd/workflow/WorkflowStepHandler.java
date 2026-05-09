package com.kd.workflow;

public interface WorkflowStepHandler {

    String getServiceAction();

    WorkflowStepResult execute(WorkflowContext context);
}
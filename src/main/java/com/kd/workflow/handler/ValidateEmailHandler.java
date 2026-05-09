package com.kd.workflow.handler;

import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class ValidateEmailHandler implements WorkflowStepHandler {

    @Override
    public String getServiceAction() {
        return "VALIDATE_EMAIL";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        String email = (String) context.getRequestData().get("email");

        if (email == null || !email.contains("@")) {
            return WorkflowStepResult.failed(
                    "INVALID_EMAIL",
                    "Email format is invalid"
            );
        }

        return WorkflowStepResult.success();
    }
}
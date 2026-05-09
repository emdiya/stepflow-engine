package com.kd.workflow.handler;

import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class ValidatePasswordHandler implements WorkflowStepHandler {

    @Override
    public String getServiceAction() {
        return "VALIDATE_PASSWORD";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        String password = (String) context.getRequestData().get("password");

        if (password == null || password.length() < 8) {
            return WorkflowStepResult.failed(
                    "WEAK_PASSWORD",
                    "Password must be at least 8 characters"
            );
        }

        return WorkflowStepResult.success();
    }
}
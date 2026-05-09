package com.kd.workflow.handler;

import com.kd.service.UserService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class CheckDuplicateEmailHandler implements WorkflowStepHandler {

    private final UserService userService;

    public CheckDuplicateEmailHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getServiceAction() {
        return "CHECK_DUPLICATE_EMAIL";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        String email = (String) context.getRequestData().get("email");

        if (userService.existsByEmail(email)) {
            return WorkflowStepResult.failed(
                    "EMAIL_ALREADY_EXISTS",
                    "Email already exists"
            );
        }

        return WorkflowStepResult.success();
    }
}
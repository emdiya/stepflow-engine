package com.kd.workflow.handler;

import com.kd.service.UserService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class CreateUserHandler implements WorkflowStepHandler {

    private final UserService userService;

    public CreateUserHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getServiceAction() {
        return "CREATE_USER_RECORD";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        String email = (String) context.getRequestData().get("email");
        String passwordHash = (String) context.getRuntimeData().get("passwordHash");

        if (passwordHash == null || passwordHash.isBlank()) {
            return WorkflowStepResult.failed(
                    "PASSWORD_HASH_MISSING",
                    "Password hash is missing from runtime data"
            );
        }

        Long userId = userService.createUser(email, passwordHash);

        context.getRuntimeData().put("userId", userId);
        context.getRuntimeData().put("email", email);
        context.getRuntimeData().put("status", "PENDING_VERIFICATION");

        return WorkflowStepResult.success();
    }
}

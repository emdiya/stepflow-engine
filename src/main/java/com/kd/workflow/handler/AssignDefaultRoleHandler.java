package com.kd.workflow.handler;

import com.kd.service.UserService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class AssignDefaultRoleHandler implements WorkflowStepHandler {

    private final UserService userService;

    public AssignDefaultRoleHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getServiceAction() {
        return "ASSIGN_DEFAULT_ROLE";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        Long userId = (Long) context.getRuntimeData().get("userId");

        if (userId == null) {
            return WorkflowStepResult.failed(
                    "USER_ID_MISSING",
                    "User ID is missing from runtime data"
            );
        }

        userService.assignDefaultRole(userId);

        return WorkflowStepResult.success();
    }
}
package com.kd.workflow.handler;

import com.kd.service.UserService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class CheckDuplicatePhoneNumberHandler implements WorkflowStepHandler {

    private final UserService userService;

    public CheckDuplicatePhoneNumberHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getServiceAction() {
        return "CHECK_DUPLICATE_PHONE_NUMBER";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String phoneNumber = (String) context.getRequestData().get("phoneNumber");

        if (userService.existsByPhoneNumber(phoneNumber)) {
            return WorkflowStepResult.failed(
                    "PHONE_NUMBER_ALREADY_EXISTS",
                    "Phone number already exists"
            );
        }

        return WorkflowStepResult.success();
    }
}

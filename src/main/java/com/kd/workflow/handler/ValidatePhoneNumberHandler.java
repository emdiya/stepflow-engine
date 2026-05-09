package com.kd.workflow.handler;

import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class ValidatePhoneNumberHandler implements WorkflowStepHandler {

    private static final String PHONE_PATTERN = "^\\d{8,15}$";

    @Override
    public String getServiceAction() {
        return "VALIDATE_PHONE_NUMBER";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String phoneNumber = (String) context.getRequestData().get("phoneNumber");

        if (phoneNumber == null || phoneNumber.isBlank()) {
            return WorkflowStepResult.failed(
                    "PHONE_NUMBER_REQUIRED",
                    "Phone number is required"
            );
        }

        if (!phoneNumber.matches(PHONE_PATTERN)) {
            return WorkflowStepResult.failed(
                    "INVALID_PHONE_NUMBER",
                    "Phone number must contain 8 to 15 digits"
            );
        }

        return WorkflowStepResult.success();
    }
}

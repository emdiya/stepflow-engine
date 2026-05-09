package com.kd.workflow.handler;

import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ValidateRequestHandler implements WorkflowStepHandler {

    @Override
    public String getServiceAction() {
        return "VALIDATE_REQUEST";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        Map<String, Object> requestData = context.getRequestData();

        if (requestData == null || requestData.isEmpty()) {
            return WorkflowStepResult.failed(
                    "REQUEST_DATA_REQUIRED",
                    "Request data is required"
            );
        }

        String email = (String) requestData.get("email");

        if (email == null || email.isBlank()) {
            return WorkflowStepResult.failed(
                    "EMAIL_REQUIRED",
                    "Email is required"
            );
        }

        String workflowCode = context.getWorkflowCode();

        if ("CREATE_USER".equals(workflowCode) || "CREATE_USER_INFORMATION".equals(workflowCode)) {
            WorkflowStepResult result = validateRequiredField(requestData, "password", "PASSWORD_REQUIRED", "Password is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "fullName", "FULL_NAME_REQUIRED", "Full name is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "phoneNumber", "PHONE_NUMBER_REQUIRED", "Phone number is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "dateOfBirth", "DATE_OF_BIRTH_REQUIRED", "Date of birth is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "address", "ADDRESS_REQUIRED", "Address is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "occupation", "OCCUPATION_REQUIRED", "Occupation is required");
            if (!result.isSuccess()) {
                return result;
            }

            result = validateRequiredField(requestData, "customerType", "CUSTOMER_TYPE_REQUIRED", "Customer type is required");
            if (!result.isSuccess()) {
                return result;
            }
        }

        return WorkflowStepResult.success();
    }

    private WorkflowStepResult validateRequiredField(
            Map<String, Object> requestData,
            String fieldName,
            String errorCode,
            String errorMessage
    ) {
        Object value = requestData.get(fieldName);

        if (!(value instanceof String stringValue) || stringValue.isBlank()) {
            return WorkflowStepResult.failed(errorCode, errorMessage);
        }

        return WorkflowStepResult.success();
    }
}

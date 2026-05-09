package com.kd.workflow.handler;

import com.kd.service.UserProfileRecord;
import com.kd.service.UserService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class CreateCustomerProfileHandler implements WorkflowStepHandler {

    private final UserService userService;

    public CreateCustomerProfileHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getServiceAction() {
        return "CREATE_CUSTOMER_PROFILE";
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

        String fullName = (String) context.getRequestData().get("fullName");
        String phoneNumber = (String) context.getRequestData().get("phoneNumber");
        String dateOfBirth = (String) context.getRequestData().get("dateOfBirth");
        String gender = (String) context.getRequestData().get("gender");
        String address = (String) context.getRequestData().get("address");
        String occupation = (String) context.getRequestData().get("occupation");
        String customerType = (String) context.getRequestData().get("customerType");

        if (fullName == null || fullName.isBlank()) {
            return WorkflowStepResult.failed("FULL_NAME_REQUIRED", "Full name is required");
        }
        if (dateOfBirth == null || dateOfBirth.isBlank()) {
            return WorkflowStepResult.failed("DATE_OF_BIRTH_REQUIRED", "Date of birth is required");
        }
        if (address == null || address.isBlank()) {
            return WorkflowStepResult.failed("ADDRESS_REQUIRED", "Address is required");
        }
        if (occupation == null || occupation.isBlank()) {
            return WorkflowStepResult.failed("OCCUPATION_REQUIRED", "Occupation is required");
        }
        if (customerType == null || customerType.isBlank()) {
            return WorkflowStepResult.failed("CUSTOMER_TYPE_REQUIRED", "Customer type is required");
        }

        UserProfileRecord profile = userService.createCustomerProfile(
                userId,
                fullName,
                phoneNumber,
                dateOfBirth,
                gender,
                address,
                occupation,
                customerType
        );

        context.getRuntimeData().put("fullName", profile.getFullName());
        context.getRuntimeData().put("phoneNumber", profile.getPhoneNumber());
        context.getRuntimeData().put("dateOfBirth", profile.getDateOfBirth());
        context.getRuntimeData().put("gender", profile.getGender());
        context.getRuntimeData().put("address", profile.getAddress());
        context.getRuntimeData().put("occupation", profile.getOccupation());
        context.getRuntimeData().put("customerType", profile.getCustomerType());
        context.getRuntimeData().put("status", profile.getStatus());

        return WorkflowStepResult.success();
    }
}

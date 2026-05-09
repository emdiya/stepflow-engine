package com.kd.dto;

import com.kd.constant.WorkflowInterfaceName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class WorkflowRequest<T> {

    @Schema(example = "CreateUserInformationWorkflow", allowableValues = {"CreateUserInformationWorkflow", "RequestOtpWorkflow", "VerifyOtpWorkflow"})
    private WorkflowInterfaceName interfaceName;

    @Schema(example = "CREATE_USER_INFORMATION")
    private String workflowId;

    @Schema(example = "STEPFLOW")
    private String appId;

    @Schema(example = "SYSTEM")
    private String userId;

    @Schema(example = "REQ-20260507185000")
    private String requestId;

    private String emailId;

    private String mobileNo;

    @Schema(example = "WEB")
    private String deviceId;

    @Schema(example = "WEB")
    private String channel;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private T requestData;

    @Schema(
            description = "Optional request metadata",
            example = "{\"ipAddress\":\"127.0.0.1\",\"platform\":\"WEB\",\"appVersion\":\"1.0.0\"}"
    )
    private Map<String, Object> metadata;

    public Map<String, Object> toRequestDataMap() {
        Map<String, Object> requestDataMap = new LinkedHashMap<>();

        if (requestData == null) {
            return requestDataMap;
        }

        if (requestData instanceof CreateUserRequest createUserRequest) {
            if (createUserRequest.getEmail() != null && !createUserRequest.getEmail().isBlank()) {
                requestDataMap.put("email", createUserRequest.getEmail());
            }
            requestDataMap.put("fullName", createUserRequest.getFullName());
            requestDataMap.put("phoneNumber", createUserRequest.getPhoneNumber());
            requestDataMap.put("dateOfBirth", createUserRequest.getDateOfBirth());
            requestDataMap.put("gender", createUserRequest.getGender());
            requestDataMap.put("address", createUserRequest.getAddress());
            requestDataMap.put("occupation", createUserRequest.getOccupation());
            requestDataMap.put("customerType", createUserRequest.getCustomerType());
            requestDataMap.put("password", createUserRequest.getPassword());
        } else if (requestData instanceof RequestOtpRequest requestOtpRequest) {
            requestDataMap.put("email", requestOtpRequest.getEmail());
        } else if (requestData instanceof VerifyOtpRequest verifyOtpRequest) {
            requestDataMap.put("email", verifyOtpRequest.getEmail());
            requestDataMap.put("otp", verifyOtpRequest.getOtp());
        }

        return requestDataMap;
    }
}

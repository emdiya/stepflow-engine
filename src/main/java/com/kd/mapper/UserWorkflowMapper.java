package com.kd.mapper;

import com.kd.dto.WorkflowRequest;
import com.kd.dto.WorkflowResponse;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.CustomerInfoView;
import com.kd.wrapper.CreateUserResponseData;
import com.kd.wrapper.ResponseHeader;
import com.kd.wrapper.ResponseStatus;
import com.kd.wrapper.SecurityView;
import com.kd.wrapper.UserView;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class UserWorkflowMapper {

    public ApiResponseWrapper<CreateUserResponseData> toSuccessResponse(
            WorkflowRequest<?> request,
            WorkflowResponse workflowResponse
    ) {
        return ApiResponseWrapper.<CreateUserResponseData>builder()
                .header(buildHeader(request, workflowResponse.getExecutionId()))
                .status(buildSuccessStatus())
                .data(buildData(workflowResponse))
                .build();
    }

    public ApiResponseWrapper<CreateUserResponseData> toErrorResponse(
            WorkflowRequest<?> request,
            String executionId,
            String errorCode,
            String errorMessage
    ) {
        return ApiResponseWrapper.<CreateUserResponseData>builder()
                .header(buildHeader(request, executionId))
                .status(ResponseStatus.builder()
                        .success(false)
                        .code(errorCode)
                        .message(errorMessage)
                        .build())
                .data(null)
                .build();
    }

    private CreateUserResponseData buildData(WorkflowResponse workflowResponse) {
        if (!workflowResponse.isSuccess() || workflowResponse.getData() == null) {
            return null;
        }

        return CreateUserResponseData.builder()
                .user(UserView.builder()
                        .id(workflowResponse.getData().get("userId"))
                        .email((String) workflowResponse.getData().get("email"))
                        .fullName((String) workflowResponse.getData().get("fullName"))
                        .phoneNumber((String) workflowResponse.getData().get("phoneNumber"))
                        .status((String) workflowResponse.getData().getOrDefault("status", "PENDING_VERIFICATION"))
                        .build())
                .customerInfo(CustomerInfoView.builder()
                        .fullName((String) workflowResponse.getData().get("fullName"))
                        .phoneNumber((String) workflowResponse.getData().get("phoneNumber"))
                        .dateOfBirth((String) workflowResponse.getData().get("dateOfBirth"))
                        .gender((String) workflowResponse.getData().get("gender"))
                        .address((String) workflowResponse.getData().get("address"))
                        .occupation((String) workflowResponse.getData().get("occupation"))
                        .customerType((String) workflowResponse.getData().get("customerType"))
                        .build())
                .security(SecurityView.builder()
                        .otpVerified(Boolean.TRUE.equals(workflowResponse.getData().get("otpVerified")))
                        .build())
                .build();
    }

    private ResponseStatus buildSuccessStatus() {
        return ResponseStatus.builder()
                .success(true)
                .code("00")
                .message("User created successfully")
                .build();
    }

    private ResponseHeader buildHeader(WorkflowRequest<?> request, String executionId) {
        return ResponseHeader.builder()
                .requestId(request != null ? request.getRequestId() : null)
                .executionId(executionId)
                .timestamp(OffsetDateTime.now().toString())
                .appId(request != null ? request.getAppId() : null)
                .interfaceName(request != null && request.getInterfaceName() != null
                        ? request.getInterfaceName().getValue()
                        : null)
                .channel(request != null ? request.getChannel() : null)
                .deviceId(request != null ? request.getDeviceId() : null)
                .build();
    }
}

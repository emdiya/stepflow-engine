package com.kd.mapper;

import com.kd.dto.WorkflowRequest;
import com.kd.dto.WorkflowResponse;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.RequestOtpResponseData;
import com.kd.wrapper.ResponseHeader;
import com.kd.wrapper.ResponseStatus;
import com.kd.wrapper.VerifyOtpResponseData;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class AuthWorkflowMapper {

    public ApiResponseWrapper<RequestOtpResponseData> toSuccessResponse(
            WorkflowRequest<?> request,
            WorkflowResponse workflowResponse
    ) {
        return ApiResponseWrapper.<RequestOtpResponseData>builder()
                .header(buildHeader(request, workflowResponse.getExecutionId()))
                .status(ResponseStatus.builder()
                        .success(true)
                        .code("00")
                        .message("OTP requested successfully")
                        .build())
                .data(RequestOtpResponseData.builder()
                        .email((String) workflowResponse.getData().get("email"))
                        .otpSent(Boolean.TRUE.equals(workflowResponse.getData().get("otpSent")))
                        .otpCode((String) workflowResponse.getData().get("otpCode"))
                        .build())
                .build();
    }

    public ApiResponseWrapper<VerifyOtpResponseData> toVerifyOtpSuccessResponse(
            WorkflowRequest<?> request,
            WorkflowResponse workflowResponse
    ) {
        return ApiResponseWrapper.<VerifyOtpResponseData>builder()
                .header(buildHeader(request, workflowResponse.getExecutionId()))
                .status(ResponseStatus.builder()
                        .success(true)
                        .code("00")
                        .message("OTP verified successfully")
                        .build())
                .data(VerifyOtpResponseData.builder()
                        .email((String) workflowResponse.getData().get("email"))
                        .otpVerified(Boolean.TRUE.equals(workflowResponse.getData().get("otpVerified")))
                        .accessToken((String) workflowResponse.getData().get("accessToken"))
                        .build())
                .build();
    }

    public ApiResponseWrapper<RequestOtpResponseData> toErrorResponse(
            WorkflowRequest<?> request,
            String executionId,
            String errorCode,
            String errorMessage
    ) {
        return ApiResponseWrapper.<RequestOtpResponseData>builder()
                .header(buildHeader(request, executionId))
                .status(ResponseStatus.builder()
                        .success(false)
                        .code(errorCode)
                        .message(errorMessage)
                        .build())
                .data(null)
                .build();
    }

    public ApiResponseWrapper<VerifyOtpResponseData> toVerifyOtpErrorResponse(
            WorkflowRequest<?> request,
            String executionId,
            String errorCode,
            String errorMessage
    ) {
        return ApiResponseWrapper.<VerifyOtpResponseData>builder()
                .header(buildHeader(request, executionId))
                .status(ResponseStatus.builder()
                        .success(false)
                        .code(errorCode)
                        .message(errorMessage)
                        .build())
                .data(null)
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

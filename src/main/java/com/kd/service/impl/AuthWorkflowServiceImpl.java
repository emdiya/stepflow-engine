package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.RequestOtpWorkflowRequest;
import com.kd.dto.VerifyOtpWorkflowRequest;
import com.kd.dto.WorkflowRequest;
import com.kd.dto.WorkflowResponse;
import com.kd.mapper.AuthWorkflowMapper;
import com.kd.service.AuthWorkflowService;
import com.kd.service.CustomLogger;
import com.kd.service.CustomLogger.LogLevel;
import com.kd.service.TokenService;
import com.kd.workflow.WorkflowEngineService;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.RequestOtpResponseData;
import com.kd.wrapper.VerifyOtpResponseData;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthWorkflowServiceImpl implements AuthWorkflowService {

    private final WorkflowEngineService workflowEngineService;
    private final CustomLogger customLogger;
    private final AuthWorkflowMapper authWorkflowMapper;
    private final TokenService tokenService;

    public AuthWorkflowServiceImpl(
            WorkflowEngineService workflowEngineService,
            CustomLogger customLogger,
            AuthWorkflowMapper authWorkflowMapper,
            TokenService tokenService
    ) {
        this.workflowEngineService = workflowEngineService;
        this.customLogger = customLogger;
        this.authWorkflowMapper = authWorkflowMapper;
        this.tokenService = tokenService;
    }

    @Override
    public ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> requestOtp(RequestOtpWorkflowRequest body) {
        if (body == null || body.getRequest() == null) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toErrorResponse(null, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request object"));
        }

        WorkflowRequest<?> request = body.getRequest();
        logIncomingRequest(request);

        if (request.getRequestData() == null) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toErrorResponse(request, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request.requestData object"));
        }

        String workflowId = request.getWorkflowId();

        if (workflowId == null || workflowId.isBlank()) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toErrorResponse(request, null,
                    "WORKFLOW_ID_REQUIRED", "workflowId is required"));
        }

        if (!isValidWorkflow(request.getInterfaceName(), workflowId)) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toErrorResponse(
                    request,
                    null,
                    "INVALID_WORKFLOW",
                    "workflowId " + workflowId + " is not allowed for interfaceName "
                            + (request.getInterfaceName() != null ? request.getInterfaceName().getValue() : null)
            ));
        }

        WorkflowResponse workflowResponse = workflowEngineService.execute(
                workflowId,
                request.toRequestDataMap()
        );

        if (!workflowResponse.isSuccess()) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toErrorResponse(
                    request,
                    workflowResponse.getExecutionId(),
                    workflowResponse.getErrorCode(),
                    workflowResponse.getErrorMessage()
            ));
        }

        return ResponseEntity.ok(authWorkflowMapper.toSuccessResponse(request, workflowResponse));
    }

    @Override
    public ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> verifyOtp(VerifyOtpWorkflowRequest body) {
        if (body == null || body.getRequest() == null) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toVerifyOtpErrorResponse(null, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request object"));
        }

        WorkflowRequest<?> request = body.getRequest();
        logIncomingRequest("Verify OTP received", request);

        if (request.getRequestData() == null) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toVerifyOtpErrorResponse(request, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request.requestData object"));
        }

        String workflowId = request.getWorkflowId();

        if (workflowId == null || workflowId.isBlank()) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toVerifyOtpErrorResponse(request, null,
                    "WORKFLOW_ID_REQUIRED", "workflowId is required"));
        }

        if (!isValidWorkflow(request.getInterfaceName(), workflowId)) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toVerifyOtpErrorResponse(
                    request,
                    null,
                    "INVALID_WORKFLOW",
                    "workflowId " + workflowId + " is not allowed for interfaceName "
                            + (request.getInterfaceName() != null ? request.getInterfaceName().getValue() : null)
            ));
        }

        WorkflowResponse workflowResponse = workflowEngineService.execute(
                workflowId,
                request.toRequestDataMap()
        );

        if (!workflowResponse.isSuccess()) {
            return ResponseEntity.badRequest().body(authWorkflowMapper.toVerifyOtpErrorResponse(
                    request,
                    workflowResponse.getExecutionId(),
                    workflowResponse.getErrorCode(),
                    workflowResponse.getErrorMessage()
            ));
        }

        String email = (String) workflowResponse.getData().get("email");
        workflowResponse.getData().put("accessToken", tokenService.issueToken(email));

        return ResponseEntity.ok(authWorkflowMapper.toVerifyOtpSuccessResponse(request, workflowResponse));
    }

    private void logIncomingRequest(WorkflowRequest<?> request) {
        logIncomingRequest("Request OTP received", request);
    }

    private void logIncomingRequest(String action, WorkflowRequest<?> request) {
        customLogger.logRequest(
                LogLevel.INFO,
                action,
                request.getRequestId(),
                request.getWorkflowId(),
                request.getInterfaceName() != null ? request.getInterfaceName().getValue() : null,
                request.getAppId(),
                request.getUserId(),
                request.getChannel(),
                request.getDeviceId(),
                sanitizeRequestData(request),
                request.getMetadata()
        );
    }

    private Map<String, Object> sanitizeRequestData(WorkflowRequest<?> request) {
        Map<String, Object> sanitizedRequestData = new LinkedHashMap<>(request.toRequestDataMap());

        if (sanitizedRequestData.containsKey("password")) {
            sanitizedRequestData.put("password", "********");
        }

        return sanitizedRequestData;
    }

    private boolean isValidWorkflow(WorkflowInterfaceName interfaceName, String workflowId) {
        return interfaceName != null && interfaceName.supportsWorkflowId(workflowId);
    }
}

package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.CreateUserInformationWorkflowRequest;
import com.kd.dto.WorkflowRequest;
import com.kd.dto.WorkflowResponse;
import com.kd.mapper.UserWorkflowMapper;
import com.kd.service.CustomLogger;
import com.kd.service.CustomLogger.LogLevel;
import com.kd.service.TokenService;
import com.kd.service.UserWorkflowService;
import com.kd.workflow.WorkflowEngineService;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.CreateUserResponseData;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserWorkflowServiceImpl implements UserWorkflowService {

    private final WorkflowEngineService workflowEngineService;
    private final CustomLogger customLogger;
    private final UserWorkflowMapper userWorkflowMapper;
    private final TokenService tokenService;

    public UserWorkflowServiceImpl(
            WorkflowEngineService workflowEngineService,
            CustomLogger customLogger,
            UserWorkflowMapper userWorkflowMapper,
            TokenService tokenService
    ) {
        this.workflowEngineService = workflowEngineService;
        this.customLogger = customLogger;
        this.userWorkflowMapper = userWorkflowMapper;
        this.tokenService = tokenService;
    }

    @Override
    public ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> createUserInformation(
            CreateUserInformationWorkflowRequest body,
            String authorizationHeader
    ) {
        if (body == null || body.getRequest() == null) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(null, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request object"));
        }

        WorkflowRequest<?> request = body.getRequest();
        logIncomingRequest(request);

        if (request.getRequestData() == null) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(request, null,
                    "INVALID_REQUEST_FORMAT", "Request must contain request.requestData object"));
        }

        String workflowId = request.getWorkflowId();

        if (workflowId == null || workflowId.isBlank()) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(request, null,
                    "WORKFLOW_ID_REQUIRED", "workflowId is required"));
        }

        if (!isValidWorkflow(request.getInterfaceName(), workflowId)) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(
                    request,
                    null,
                    "INVALID_WORKFLOW",
                    "workflowId " + workflowId + " is not allowed for interfaceName "
                            + (request.getInterfaceName() != null ? request.getInterfaceName().getValue() : null)
            ));
        }

        String accessToken = extractBearerToken(authorizationHeader);
        if (accessToken == null) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(
                    request,
                    null,
                    "ACCESS_TOKEN_REQUIRED",
                    "Authorization Bearer token is required"
            ));
        }

        if (!tokenService.isValid(accessToken)) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(
                    request,
                    null,
                    "INVALID_ACCESS_TOKEN",
                    "Access token is invalid"
            ));
        }

        Map<String, Object> requestData = new LinkedHashMap<>(request.toRequestDataMap());
        requestData.put("email", tokenService.resolveEmail(accessToken));

        WorkflowResponse workflowResponse = workflowEngineService.execute(
                workflowId,
                requestData
        );

        if (!workflowResponse.isSuccess()) {
            return ResponseEntity.badRequest().body(userWorkflowMapper.toErrorResponse(
                    request,
                    workflowResponse.getExecutionId(),
                    workflowResponse.getErrorCode(),
                    workflowResponse.getErrorMessage()
            ));
        }

        return ResponseEntity.ok(userWorkflowMapper.toSuccessResponse(request, workflowResponse));
    }

    private void logIncomingRequest(WorkflowRequest<?> request) {
        customLogger.logRequest(
                LogLevel.INFO,
                "Create user request received",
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

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authorizationHeader.substring("Bearer ".length()).trim();
        return token.isBlank() ? null : token;
    }
}

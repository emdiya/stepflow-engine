package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.WorkflowStepView;
import com.kd.dto.WorkflowTestGuideResponse;
import com.kd.entity.WorkflowDetail;
import com.kd.repository.WorkflowDetailRepository;
import com.kd.service.WorkflowGuideService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkflowGuideServiceImpl implements WorkflowGuideService {

    private final WorkflowDetailRepository workflowDetailRepository;

    public WorkflowGuideServiceImpl(WorkflowDetailRepository workflowDetailRepository) {
        this.workflowDetailRepository = workflowDetailRepository;
    }

    @Override
    public WorkflowTestGuideResponse buildTestGuide(String workflowId) {
        List<WorkflowDetail> steps = workflowDetailRepository.findByWorkflowCodeAndIsActiveOrderByStepNumberAsc(
                workflowId,
                true
        );

        return WorkflowTestGuideResponse.builder()
                .workflowId(workflowId)
                .endpoint(resolveEndpoint(workflowId))
                .method("POST")
                .swaggerUiUrl("/swagger-ui.html")
                .apiDocsUrl("/v3/api-docs")
                .steps(steps.stream()
                        .map(this::toStepView)
                        .toList())
                .testSteps(buildTestSteps(workflowId, steps))
                .sampleRequest(buildSampleRequest(workflowId, steps))
                .build();
    }

    private WorkflowStepView toStepView(WorkflowDetail step) {
        return WorkflowStepView.builder()
                .stepNumber(step.getStepNumber())
                .mainStep(step.getMainStep())
                .subStep(step.getSubStep())
                .serviceAction(step.getServiceAction())
                .required(step.getIsRequired())
                .active(step.getIsActive())
                .build();
    }

    private List<String> buildTestSteps(String workflowId, List<WorkflowDetail> steps) {
        if ("REQUEST_OTP".equals(workflowId)) {
            return List.of(
                    "Open /swagger-ui.html and expand the Workflow Guide section.",
                    "Call GET /api/v1/workflows/REQUEST_OTP/test-guide to inspect the active workflow steps.",
                    "Execute POST /api/v1/auth/request-otp from Swagger UI with the sample request."
            );
        }
        if ("VERIFY_OTP".equals(workflowId)) {
            return List.of(
                    "Open /swagger-ui.html and expand the Workflow Guide section.",
                    "Call GET /api/v1/workflows/VERIFY_OTP/test-guide to inspect the active workflow steps.",
                    "Execute POST /api/v1/auth/verify-otp from Swagger UI with the sample request."
            );
        }

        return List.of(
                "Open /swagger-ui.html and expand the Workflow Guide section.",
                "Call GET /api/v1/workflows/" + workflowId + "/test-guide to inspect the active workflow steps.",
                "Request OTP first, verify OTP second, copy the returned access token, then execute POST /api/v1/users/information with Authorization: Bearer <token>."
        );
    }

    private Map<String, Object> buildSampleRequest(String workflowId, List<WorkflowDetail> steps) {
        if ("REQUEST_OTP".equals(workflowId)) {
            return buildRequestOtpSampleRequest();
        }
        if ("VERIFY_OTP".equals(workflowId)) {
            return buildVerifyOtpSampleRequest();
        }

        Map<String, Object> requestData = new LinkedHashMap<>();
        requestData.put("fullName", "Kai Dara");
        requestData.put("phoneNumber", "012345678");
        requestData.put("dateOfBirth", "1995-08-21");
        requestData.put("gender", "MALE");
        requestData.put("address", "Phnom Penh");
        requestData.put("occupation", "Engineer");
        requestData.put("customerType", "INDIVIDUAL");
        requestData.put("password", "Password123");

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("ipAddress", "127.0.0.1");
        metadata.put("platform", "WEB");
        metadata.put("appVersion", "1.0.0");

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("interfaceName", WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW.getValue());
        request.put("workflowId", workflowId);
        request.put("appId", "STEPFLOW");
        request.put("userId", "SYSTEM");
        request.put("requestId", "REQ-20260507185000");
        request.put("deviceId", "WEB");
        request.put("channel", "WEB");
        request.put("requestData", requestData);
        request.put("metadata", metadata);

        Map<String, Object> sampleRequest = new LinkedHashMap<>();
        sampleRequest.put("request", request);
        return sampleRequest;
    }

    private String resolveEndpoint(String workflowId) {
        if ("REQUEST_OTP".equals(workflowId)) {
            return "/api/v1/auth/request-otp";
        }
        if ("VERIFY_OTP".equals(workflowId)) {
            return "/api/v1/auth/verify-otp";
        }
        return "/api/v1/users/information";
    }

    private Map<String, Object> buildRequestOtpSampleRequest() {
        Map<String, Object> requestData = new LinkedHashMap<>();
        requestData.put("email", "test2@example.com");

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("ipAddress", "127.0.0.1");
        metadata.put("platform", "WEB");
        metadata.put("appVersion", "1.0.0");

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("interfaceName", WorkflowInterfaceName.REQUEST_OTP_WORKFLOW.getValue());
        request.put("workflowId", "REQUEST_OTP");
        request.put("appId", "STEPFLOW");
        request.put("userId", "SYSTEM");
        request.put("requestId", "REQ-20260507223000");
        request.put("deviceId", "WEB");
        request.put("channel", "WEB");
        request.put("requestData", requestData);
        request.put("metadata", metadata);

        Map<String, Object> sampleRequest = new LinkedHashMap<>();
        sampleRequest.put("request", request);
        return sampleRequest;
    }

    private Map<String, Object> buildVerifyOtpSampleRequest() {
        Map<String, Object> requestData = new LinkedHashMap<>();
        requestData.put("email", "test2@example.com");
        requestData.put("otp", "123456");

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("ipAddress", "127.0.0.1");
        metadata.put("platform", "WEB");
        metadata.put("appVersion", "1.0.0");

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("interfaceName", WorkflowInterfaceName.VERIFY_OTP_WORKFLOW.getValue());
        request.put("workflowId", "VERIFY_OTP");
        request.put("appId", "STEPFLOW");
        request.put("userId", "SYSTEM");
        request.put("requestId", "REQ-20260508001000");
        request.put("deviceId", "WEB");
        request.put("channel", "WEB");
        request.put("requestData", requestData);
        request.put("metadata", metadata);

        Map<String, Object> sampleRequest = new LinkedHashMap<>();
        sampleRequest.put("request", request);
        return sampleRequest;
    }
}

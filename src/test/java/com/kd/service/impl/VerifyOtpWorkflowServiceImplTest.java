package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.VerifyOtpRequest;
import com.kd.dto.VerifyOtpWorkflowRequest;
import com.kd.dto.WorkflowRequest;
import com.kd.entity.WorkflowDetail;
import com.kd.entity.WorkflowExecution;
import com.kd.entity.WorkflowExecutionDetail;
import com.kd.mapper.AuthWorkflowMapper;
import com.kd.repository.WorkflowDetailRepository;
import com.kd.repository.WorkflowExecutionDetailRepository;
import com.kd.repository.WorkflowExecutionRepository;
import com.kd.service.CustomLogger;
import com.kd.service.OtpService;
import com.kd.service.TokenService;
import com.kd.workflow.WorkflowEngineService;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.handler.SaveAuditLogHandler;
import com.kd.workflow.handler.ValidateEmailHandler;
import com.kd.workflow.handler.VerifyOtpHandler;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.VerifyOtpResponseData;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VerifyOtpWorkflowServiceImplTest {

    private final CustomLogger customLogger = new CustomLogger();
    private final AuthWorkflowMapper authWorkflowMapper = new AuthWorkflowMapper();
    private final TokenService tokenService = new TokenService();

    @Test
    void verifyOtpAcceptsNestedRequestEnvelope() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        VerifyOtpWorkflowRequest body = new VerifyOtpWorkflowRequest();
        WorkflowRequest<VerifyOtpRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.VERIFY_OTP_WORKFLOW);
        request.setWorkflowId("VERIFY_OTP");
        request.setAppId("STEPFLOW");
        request.setUserId("SYSTEM");
        request.setRequestId("REQ-20260508001000");
        request.setDeviceId("WEB");
        request.setChannel("WEB");

        VerifyOtpRequest requestData = new VerifyOtpRequest();
        requestData.setEmail("test2@example.com");
        requestData.setOtp("123456");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> response = service.verifyOtp(body);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("REQ-20260508001000", response.getBody().getHeader().getRequestId());
        assertEquals(WorkflowInterfaceName.VERIFY_OTP_WORKFLOW.getValue(), response.getBody().getHeader().getInterfaceName());
        assertEquals("00", response.getBody().getStatus().getCode());
        assertEquals("test2@example.com", response.getBody().getData().getEmail());
        assertTrue(response.getBody().getData().isOtpVerified());
        assertNotNull(response.getBody().getData().getAccessToken());
    }

    @Test
    void verifyOtpRejectsMissingRequestData() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        VerifyOtpWorkflowRequest body = new VerifyOtpWorkflowRequest();
        WorkflowRequest<VerifyOtpRequest> request = new WorkflowRequest<>();
        request.setWorkflowId("VERIFY_OTP");
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> response = service.verifyOtp(body);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_REQUEST_FORMAT", response.getBody().getStatus().getCode());
        assertNull(response.getBody().getData());
    }

    @Test
    void verifyOtpRejectsWrongWorkflowForInterface() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        VerifyOtpWorkflowRequest body = new VerifyOtpWorkflowRequest();
        WorkflowRequest<VerifyOtpRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.VERIFY_OTP_WORKFLOW);
        request.setWorkflowId("REQUEST_OTP");
        VerifyOtpRequest requestData = new VerifyOtpRequest();
        requestData.setEmail("test2@example.com");
        requestData.setOtp("123456");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> response = service.verifyOtp(body);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_WORKFLOW", response.getBody().getStatus().getCode());
    }

    private WorkflowEngineService buildWorkflowEngineService() {
        List<WorkflowDetail> workflowSteps = List.of(
                workflowStep(1, "VALIDATE_EMAIL"),
                workflowStep(2, "VERIFY_OTP"),
                workflowStep(3, "SAVE_AUDIT_LOG")
        );

        WorkflowDetailRepository detailRepository = buildWorkflowDetailRepository(workflowSteps);
        WorkflowExecutionRepository executionRepository = buildWorkflowExecutionRepository();
        WorkflowExecutionDetailRepository executionDetailRepository = buildWorkflowExecutionDetailRepository();

        OtpService otpService = new OtpService();
        otpService.generateOtp("test2@example.com");
        List<WorkflowStepHandler> handlers = List.of(
                new ValidateEmailHandler(),
                new VerifyOtpHandler(otpService),
                new SaveAuditLogHandler(new com.kd.service.AuditService())
        );

        return new WorkflowEngineService(
                detailRepository,
                executionRepository,
                executionDetailRepository,
                handlers
        );
    }

    private WorkflowDetail workflowStep(int stepNumber, String serviceAction) {
        WorkflowDetail step = new WorkflowDetail();
        step.setWorkflowCode("VERIFY_OTP");
        step.setStepNumber(stepNumber);
        step.setMainStep("TEST");
        step.setSubStep(serviceAction);
        step.setServiceAction(serviceAction);
        step.setServiceType("INTERNAL");
        step.setIsRequired(true);
        step.setIsActive(true);
        return step;
    }

    @SuppressWarnings("unchecked")
    private WorkflowDetailRepository buildWorkflowDetailRepository(List<WorkflowDetail> workflowSteps) {
        return (WorkflowDetailRepository) Proxy.newProxyInstance(
                WorkflowDetailRepository.class.getClassLoader(),
                new Class[]{WorkflowDetailRepository.class},
                (proxy, method, args) -> {
                    if ("findByWorkflowCodeAndIsActiveOrderByStepNumberAsc".equals(method.getName())) {
                        return workflowSteps;
                    }
                    if ("findById".equals(method.getName())) {
                        return Optional.empty();
                    }
                    if ("existsById".equals(method.getName())) {
                        return false;
                    }
                    if ("count".equals(method.getName())) {
                        return 0L;
                    }
                    return null;
                }
        );
    }

    @SuppressWarnings("unchecked")
    private WorkflowExecutionRepository buildWorkflowExecutionRepository() {
        List<WorkflowExecution> executions = new ArrayList<>();
        return (WorkflowExecutionRepository) Proxy.newProxyInstance(
                WorkflowExecutionRepository.class.getClassLoader(),
                new Class[]{WorkflowExecutionRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        WorkflowExecution execution = (WorkflowExecution) args[0];
                        executions.add(execution);
                        return execution;
                    }
                    if ("findByExecutionId".equals(method.getName())) {
                        return executions.stream().filter(execution -> execution.getExecutionId().equals(args[0])).findFirst();
                    }
                    if ("findById".equals(method.getName())) {
                        return Optional.empty();
                    }
                    if ("existsById".equals(method.getName())) {
                        return false;
                    }
                    if ("count".equals(method.getName())) {
                        return (long) executions.size();
                    }
                    return null;
                }
        );
    }

    @SuppressWarnings("unchecked")
    private WorkflowExecutionDetailRepository buildWorkflowExecutionDetailRepository() {
        List<WorkflowExecutionDetail> executionDetails = new ArrayList<>();
        return (WorkflowExecutionDetailRepository) Proxy.newProxyInstance(
                WorkflowExecutionDetailRepository.class.getClassLoader(),
                new Class[]{WorkflowExecutionDetailRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        WorkflowExecutionDetail detail = (WorkflowExecutionDetail) args[0];
                        executionDetails.add(detail);
                        return detail;
                    }
                    if ("findById".equals(method.getName())) {
                        return Optional.empty();
                    }
                    if ("existsById".equals(method.getName())) {
                        return false;
                    }
                    if ("count".equals(method.getName())) {
                        return (long) executionDetails.size();
                    }
                    return null;
                }
        );
    }
}

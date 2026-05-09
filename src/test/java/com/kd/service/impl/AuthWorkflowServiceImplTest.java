package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.RequestOtpRequest;
import com.kd.dto.RequestOtpWorkflowRequest;
import com.kd.dto.WorkflowRequest;
import com.kd.entity.WorkflowDetail;
import com.kd.entity.WorkflowExecution;
import com.kd.entity.WorkflowExecutionDetail;
import com.kd.mapper.AuthWorkflowMapper;
import com.kd.entity.CustomerProfile;
import com.kd.entity.UserAccount;
import com.kd.repository.CustomerProfileRepository;
import com.kd.repository.WorkflowDetailRepository;
import com.kd.repository.WorkflowExecutionDetailRepository;
import com.kd.repository.WorkflowExecutionRepository;
import com.kd.repository.UserAccountRepository;
import com.kd.service.CustomLogger;
import com.kd.service.OtpService;
import com.kd.service.TokenService;
import com.kd.service.UserService;
import com.kd.workflow.WorkflowEngineService;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.handler.CheckDuplicateEmailHandler;
import com.kd.workflow.handler.GenerateOtpHandler;
import com.kd.workflow.handler.SaveAuditLogHandler;
import com.kd.workflow.handler.SendOtpHandler;
import com.kd.workflow.handler.ValidateRequestHandler;
import com.kd.workflow.handler.ValidateEmailHandler;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.RequestOtpResponseData;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthWorkflowServiceImplTest {

    private final CustomLogger customLogger = new CustomLogger();
    private final AuthWorkflowMapper authWorkflowMapper = new AuthWorkflowMapper();
    private final TokenService tokenService = new TokenService();

    @Test
    void requestOtpAcceptsNestedRequestEnvelope() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        RequestOtpWorkflowRequest body = new RequestOtpWorkflowRequest();
        WorkflowRequest<RequestOtpRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.REQUEST_OTP_WORKFLOW);
        request.setWorkflowId("REQUEST_OTP");
        request.setAppId("STEPFLOW");
        request.setUserId("SYSTEM");
        request.setRequestId("REQ-20260507223000");
        request.setDeviceId("WEB");
        request.setChannel("WEB");

        RequestOtpRequest requestData = new RequestOtpRequest();
        requestData.setEmail("test2@example.com");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> response = service.requestOtp(body);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("REQ-20260507223000", response.getBody().getHeader().getRequestId());
        assertEquals(WorkflowInterfaceName.REQUEST_OTP_WORKFLOW.getValue(), response.getBody().getHeader().getInterfaceName());
        assertEquals("00", response.getBody().getStatus().getCode());
        assertEquals("test2@example.com", response.getBody().getData().getEmail());
        assertTrue(response.getBody().getData().isOtpSent());
        assertEquals("123456", response.getBody().getData().getOtpCode());
    }

    @Test
    void requestOtpRejectsMissingRequestData() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        RequestOtpWorkflowRequest body = new RequestOtpWorkflowRequest();
        WorkflowRequest<RequestOtpRequest> request = new WorkflowRequest<>();
        request.setWorkflowId("REQUEST_OTP");
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> response = service.requestOtp(body);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_REQUEST_FORMAT", response.getBody().getStatus().getCode());
        assertNull(response.getBody().getData());
    }

    @Test
    void requestOtpRejectsWrongWorkflowForInterface() {
        AuthWorkflowServiceImpl service = new AuthWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                authWorkflowMapper,
                tokenService
        );

        RequestOtpWorkflowRequest body = new RequestOtpWorkflowRequest();
        WorkflowRequest<RequestOtpRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.REQUEST_OTP_WORKFLOW);
        request.setWorkflowId("CREATE_USER");
        RequestOtpRequest requestData = new RequestOtpRequest();
        requestData.setEmail("test2@example.com");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> response = service.requestOtp(body);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_WORKFLOW", response.getBody().getStatus().getCode());
    }

    private WorkflowEngineService buildWorkflowEngineService() {
        List<WorkflowDetail> workflowSteps = List.of(
                workflowStep(1, "VALIDATE_REQUEST"),
                workflowStep(2, "VALIDATE_EMAIL"),
                workflowStep(3, "CHECK_DUPLICATE_EMAIL"),
                workflowStep(4, "GENERATE_OTP"),
                workflowStep(5, "SEND_OTP"),
                workflowStep(6, "SAVE_AUDIT_LOG")
        );

        WorkflowDetailRepository detailRepository = buildWorkflowDetailRepository(workflowSteps);
        WorkflowExecutionRepository executionRepository = buildWorkflowExecutionRepository();
        WorkflowExecutionDetailRepository executionDetailRepository = buildWorkflowExecutionDetailRepository();

        OtpService otpService = new OtpService();
        UserService userService = buildUserService();
        List<WorkflowStepHandler> handlers = List.of(
                new ValidateRequestHandler(),
                new ValidateEmailHandler(),
                new CheckDuplicateEmailHandler(userService),
                new GenerateOtpHandler(otpService),
                new SendOtpHandler(otpService),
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
        step.setWorkflowCode("REQUEST_OTP");
        step.setStepNumber(stepNumber);
        step.setMainStep("TEST");
        step.setSubStep(serviceAction);
        step.setServiceAction(serviceAction);
        step.setServiceType("INTERNAL");
        step.setIsRequired(true);
        step.setIsActive(true);
        return step;
    }

    private UserService buildUserService() {
        Map<Long, UserAccount> userAccounts = new LinkedHashMap<>();
        Map<Long, CustomerProfile> customerProfiles = new LinkedHashMap<>();
        AtomicLong userIdGenerator = new AtomicLong(1000);
        AtomicLong customerProfileIdGenerator = new AtomicLong(2000);

        UserAccountRepository userAccountRepository = (UserAccountRepository) Proxy.newProxyInstance(
                UserAccountRepository.class.getClassLoader(),
                new Class[]{UserAccountRepository.class},
                (proxy, method, args) -> {
                    if ("existsByEmail".equals(method.getName())) {
                        String email = (String) args[0];
                        return userAccounts.values().stream().anyMatch(account -> account.getEmail().equals(email));
                    }
                    if ("save".equals(method.getName())) {
                        UserAccount account = (UserAccount) args[0];
                        if (account.getId() == null) {
                            account.setId(userIdGenerator.incrementAndGet());
                        }
                        userAccounts.put(account.getId(), account);
                        return account;
                    }
                    if ("findById".equals(method.getName())) {
                        return Optional.ofNullable(userAccounts.get(args[0]));
                    }
                    if ("findAll".equals(method.getName())) {
                        return new ArrayList<>(userAccounts.values());
                    }
                    if ("count".equals(method.getName())) {
                        return (long) userAccounts.size();
                    }
                    if ("existsById".equals(method.getName())) {
                        return userAccounts.containsKey(args[0]);
                    }
                    return null;
                }
        );

        CustomerProfileRepository customerProfileRepository = (CustomerProfileRepository) Proxy.newProxyInstance(
                CustomerProfileRepository.class.getClassLoader(),
                new Class[]{CustomerProfileRepository.class},
                (proxy, method, args) -> {
                    if ("existsByPhoneNumber".equals(method.getName())) {
                        String phoneNumber = (String) args[0];
                        return customerProfiles.values().stream()
                                .anyMatch(profile -> profile.getPhoneNumber().equals(phoneNumber));
                    }
                    if ("findByUserAccountId".equals(method.getName())) {
                        Long userId = (Long) args[0];
                        return customerProfiles.values().stream()
                                .filter(profile -> profile.getUserAccount().getId().equals(userId))
                                .findFirst();
                    }
                    if ("save".equals(method.getName())) {
                        CustomerProfile profile = (CustomerProfile) args[0];
                        if (profile.getId() == null) {
                            profile.setId(customerProfileIdGenerator.incrementAndGet());
                        }
                        customerProfiles.put(profile.getId(), profile);
                        return profile;
                    }
                    if ("findAll".equals(method.getName())) {
                        return new ArrayList<>(customerProfiles.values());
                    }
                    if ("count".equals(method.getName())) {
                        return (long) customerProfiles.size();
                    }
                    if ("existsById".equals(method.getName())) {
                        return customerProfiles.containsKey(args[0]);
                    }
                    return null;
                }
        );

        return new UserService(userAccountRepository, customerProfileRepository);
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

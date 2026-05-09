package com.kd.service.impl;

import com.kd.constant.WorkflowInterfaceName;
import com.kd.dto.CreateUserRequest;
import com.kd.dto.CreateUserInformationWorkflowRequest;
import com.kd.dto.WorkflowRequest;
import com.kd.entity.WorkflowDetail;
import com.kd.entity.WorkflowExecution;
import com.kd.entity.WorkflowExecutionDetail;
import com.kd.mapper.UserWorkflowMapper;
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
import com.kd.workflow.handler.AssignDefaultRoleHandler;
import com.kd.workflow.handler.CheckDuplicateEmailHandler;
import com.kd.workflow.handler.CheckDuplicatePhoneNumberHandler;
import com.kd.workflow.handler.CheckVerifiedOtpHandler;
import com.kd.workflow.handler.CreateCustomerProfileHandler;
import com.kd.workflow.handler.CreateUserHandler;
import com.kd.workflow.handler.HashPasswordHandler;
import com.kd.workflow.handler.ValidateEmailHandler;
import com.kd.workflow.handler.ValidatePhoneNumberHandler;
import com.kd.workflow.handler.ValidateRequestHandler;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.CreateUserResponseData;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserWorkflowServiceImplTest {

    private final CustomLogger customLogger = new CustomLogger();
    private final UserWorkflowMapper userWorkflowMapper = new UserWorkflowMapper();
    private final TokenService tokenService = new TokenService();

    @Test
    void createUserInformationAcceptsNestedRequestEnvelope() {
        String accessToken = tokenService.issueToken("test2@example.com");
        UserWorkflowServiceImpl service = new UserWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                userWorkflowMapper,
                tokenService
        );

        CreateUserInformationWorkflowRequest body = new CreateUserInformationWorkflowRequest();
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW);
        request.setWorkflowId("CREATE_USER_INFORMATION");
        request.setAppId("STEPFLOW");
        request.setUserId("SYSTEM");
        request.setRequestId("REQ-20260507185000");
        request.setDeviceId("WEB");
        request.setChannel("WEB");

        CreateUserRequest requestData = new CreateUserRequest();
        requestData.setPassword("Password123");
        requestData.setFullName("Kai Dara");
        requestData.setPhoneNumber("012345678");
        requestData.setDateOfBirth("1995-08-21");
        requestData.setGender("MALE");
        requestData.setAddress("Phnom Penh");
        requestData.setOccupation("Engineer");
        requestData.setCustomerType("INDIVIDUAL");
        request.setRequestData(requestData);

        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> response =
                service.createUserInformation(body, "Bearer " + accessToken);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("REQ-20260507185000", response.getBody().getHeader().getRequestId());
        assertEquals(WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW.getValue(), response.getBody().getHeader().getInterfaceName());
        assertEquals("00", response.getBody().getStatus().getCode());
        assertEquals("test2@example.com", response.getBody().getData().getUser().getEmail());
        assertEquals("Kai Dara", response.getBody().getData().getUser().getFullName());
        assertEquals("012345678", response.getBody().getData().getUser().getPhoneNumber());
        assertEquals("PENDING_VERIFICATION", response.getBody().getData().getUser().getStatus());
        assertEquals("Phnom Penh", response.getBody().getData().getCustomerInfo().getAddress());
        assertEquals("INDIVIDUAL", response.getBody().getData().getCustomerInfo().getCustomerType());
        assertTrue(response.getBody().getData().getSecurity().isOtpVerified());
    }

    @Test
    void createUserInformationRejectsMissingRequestData() {
        UserWorkflowServiceImpl service = new UserWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                userWorkflowMapper,
                tokenService
        );

        CreateUserInformationWorkflowRequest body = new CreateUserInformationWorkflowRequest();
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        request.setWorkflowId("CREATE_USER_INFORMATION");
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> response =
                service.createUserInformation(body, "Bearer any-token");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_REQUEST_FORMAT", response.getBody().getStatus().getCode());
        assertNull(response.getBody().getData());
    }

    @Test
    void createUserInformationRejectsWrongWorkflowForInterface() {
        UserWorkflowServiceImpl service = new UserWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                userWorkflowMapper,
                tokenService
        );

        CreateUserInformationWorkflowRequest body = new CreateUserInformationWorkflowRequest();
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW);
        request.setWorkflowId("REQUEST_OTP");

        CreateUserRequest requestData = new CreateUserRequest();
        requestData.setPassword("Password123");
        requestData.setFullName("Kai Dara");
        requestData.setPhoneNumber("012345678");
        requestData.setDateOfBirth("1995-08-21");
        requestData.setGender("MALE");
        requestData.setAddress("Phnom Penh");
        requestData.setOccupation("Engineer");
        requestData.setCustomerType("INDIVIDUAL");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> response =
                service.createUserInformation(body, "Bearer any-token");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("INVALID_WORKFLOW", response.getBody().getStatus().getCode());
    }

    @Test
    void createUserInformationReturnsWorkflowFailureInsteadOfFakeSuccess() {
        String accessToken = tokenService.issueToken("test2@example.com");
        UserWorkflowServiceImpl service = new UserWorkflowServiceImpl(
                buildWorkflowEngineServiceWithOtpVerification(),
                customLogger,
                userWorkflowMapper,
                tokenService
        );

        CreateUserInformationWorkflowRequest body = new CreateUserInformationWorkflowRequest();
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW);
        request.setWorkflowId("CREATE_USER_INFORMATION");

        CreateUserRequest requestData = new CreateUserRequest();
        requestData.setFullName("Kai Dara");
        requestData.setPhoneNumber("012345678");
        requestData.setDateOfBirth("1995-08-21");
        requestData.setGender("MALE");
        requestData.setAddress("Phnom Penh");
        requestData.setOccupation("Engineer");
        requestData.setCustomerType("INDIVIDUAL");
        requestData.setPassword("Password123");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> response =
                service.createUserInformation(body, "Bearer " + accessToken);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getStatus().isSuccess());
        assertEquals("OTP_NOT_VERIFIED", response.getBody().getStatus().getCode());
        assertEquals("OTP must be verified before creating the user", response.getBody().getStatus().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void requestDataMapDoesNotIncludeOtp() {
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        CreateUserRequest requestData = new CreateUserRequest();
        requestData.setPassword("Password123");
        requestData.setFullName("Kai Dara");
        requestData.setPhoneNumber("012345678");
        requestData.setDateOfBirth("1995-08-21");
        requestData.setGender("MALE");
        requestData.setAddress("Phnom Penh");
        requestData.setOccupation("Engineer");
        requestData.setCustomerType("INDIVIDUAL");
        request.setRequestData(requestData);

        Map<String, Object> mappedRequestData = request.toRequestDataMap();

        assertFalse(mappedRequestData.containsKey("email"));
        assertEquals("Kai Dara", mappedRequestData.get("fullName"));
        assertEquals("012345678", mappedRequestData.get("phoneNumber"));
        assertEquals("Password123", mappedRequestData.get("password"));
        assertFalse(mappedRequestData.containsKey("otp"));
    }

    @Test
    void createUserInformationRejectsMissingAccessToken() {
        UserWorkflowServiceImpl service = new UserWorkflowServiceImpl(
                buildWorkflowEngineService(),
                customLogger,
                userWorkflowMapper,
                tokenService
        );

        CreateUserInformationWorkflowRequest body = new CreateUserInformationWorkflowRequest();
        WorkflowRequest<CreateUserRequest> request = new WorkflowRequest<>();
        request.setInterfaceName(WorkflowInterfaceName.CREATE_USER_INFORMATION_WORKFLOW);
        request.setWorkflowId("CREATE_USER_INFORMATION");

        CreateUserRequest requestData = new CreateUserRequest();
        requestData.setFullName("Kai Dara");
        requestData.setPhoneNumber("012345678");
        requestData.setDateOfBirth("1995-08-21");
        requestData.setGender("MALE");
        requestData.setAddress("Phnom Penh");
        requestData.setOccupation("Engineer");
        requestData.setCustomerType("INDIVIDUAL");
        requestData.setPassword("Password123");
        request.setRequestData(requestData);
        body.setRequest(request);

        ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> response =
                service.createUserInformation(body, null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ACCESS_TOKEN_REQUIRED", response.getBody().getStatus().getCode());
    }

    private WorkflowEngineService buildWorkflowEngineService() {
        List<WorkflowDetail> workflowSteps = List.of(
                workflowStep(1, "VALIDATE_REQUEST"),
                workflowStep(2, "VALIDATE_EMAIL"),
                workflowStep(3, "VALIDATE_PHONE_NUMBER"),
                workflowStep(4, "CHECK_DUPLICATE_EMAIL"),
                workflowStep(5, "CHECK_DUPLICATE_PHONE_NUMBER"),
                workflowStep(6, "CHECK_VERIFIED_OTP"),
                workflowStep(7, "HASH_PASSWORD"),
                workflowStep(8, "CREATE_USER_RECORD"),
                workflowStep(9, "CREATE_CUSTOMER_PROFILE"),
                workflowStep(10, "ASSIGN_DEFAULT_ROLE")
        );

        WorkflowDetailRepository detailRepository = buildWorkflowDetailRepository(workflowSteps);
        WorkflowExecutionRepository executionRepository = buildWorkflowExecutionRepository();
        WorkflowExecutionDetailRepository executionDetailRepository = buildWorkflowExecutionDetailRepository();

        UserService userService = buildUserService();
        OtpService otpService = new OtpService();
        otpService.generateOtp("test2@example.com");
        otpService.verify("test2@example.com", "123456");
        List<WorkflowStepHandler> handlers = List.of(
                new ValidateRequestHandler(),
                new ValidateEmailHandler(),
                new ValidatePhoneNumberHandler(),
                new CheckDuplicateEmailHandler(userService),
                new CheckDuplicatePhoneNumberHandler(userService),
                new CheckVerifiedOtpHandler(otpService),
                new HashPasswordHandler(),
                new CreateUserHandler(userService),
                new CreateCustomerProfileHandler(userService),
                new AssignDefaultRoleHandler(userService)
        );

        return new WorkflowEngineService(
                detailRepository,
                executionRepository,
                executionDetailRepository,
                handlers
        );
    }

    private WorkflowEngineService buildWorkflowEngineServiceWithOtpVerification() {
        List<WorkflowDetail> workflowSteps = List.of(
                workflowStep(1, "VALIDATE_REQUEST"),
                workflowStep(2, "VALIDATE_EMAIL"),
                workflowStep(3, "VALIDATE_PHONE_NUMBER"),
                workflowStep(4, "CHECK_DUPLICATE_EMAIL"),
                workflowStep(5, "CHECK_DUPLICATE_PHONE_NUMBER"),
                workflowStep(6, "CHECK_VERIFIED_OTP"),
                workflowStep(7, "HASH_PASSWORD"),
                workflowStep(8, "CREATE_USER_RECORD"),
                workflowStep(9, "CREATE_CUSTOMER_PROFILE"),
                workflowStep(10, "ASSIGN_DEFAULT_ROLE")
        );

        WorkflowDetailRepository detailRepository = buildWorkflowDetailRepository(workflowSteps);
        WorkflowExecutionRepository executionRepository = buildWorkflowExecutionRepository();
        WorkflowExecutionDetailRepository executionDetailRepository = buildWorkflowExecutionDetailRepository();

        UserService userService = buildUserService();
        OtpService otpService = new OtpService();
        List<WorkflowStepHandler> handlers = List.of(
                new ValidateRequestHandler(),
                new ValidateEmailHandler(),
                new ValidatePhoneNumberHandler(),
                new CheckDuplicateEmailHandler(userService),
                new CheckDuplicatePhoneNumberHandler(userService),
                new CheckVerifiedOtpHandler(otpService),
                new HashPasswordHandler(),
                new CreateUserHandler(userService),
                new CreateCustomerProfileHandler(userService),
                new AssignDefaultRoleHandler(userService)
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
        step.setWorkflowCode("CREATE_USER_INFORMATION");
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
                    return defaultValue(method.getReturnType());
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
                    return defaultValue(method.getReturnType());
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
                    if ("save".equals(method.getName())) {
                        return args[0];
                    }
                    if ("saveAll".equals(method.getName())) {
                        return args[0];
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
                    if ("deleteById".equals(method.getName()) || "delete".equals(method.getName())
                            || "deleteAllById".equals(method.getName()) || "deleteAll".equals(method.getName())
                            || "flush".equals(method.getName())) {
                        return null;
                    }
                    if ("findAll".equals(method.getName())) {
                        return workflowSteps;
                    }
                    return defaultValue(method.getReturnType());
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
                        return executions.stream()
                                .filter(execution -> execution.getExecutionId().equals(args[0]))
                                .findFirst();
                    }
                    if ("findAll".equals(method.getName())) {
                        return executions;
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
                    if ("deleteById".equals(method.getName()) || "delete".equals(method.getName())
                            || "deleteAllById".equals(method.getName()) || "deleteAll".equals(method.getName())
                            || "flush".equals(method.getName())) {
                        return null;
                    }
                    return defaultValue(method.getReturnType());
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
                    if ("findByExecutionIdOrderByStepNumberAsc".equals(method.getName())) {
                        return executionDetails.stream()
                                .filter(detail -> detail.getExecutionId().equals(args[0]))
                                .toList();
                    }
                    if ("findByExecutionIdAndStatus".equals(method.getName())) {
                        return executionDetails.stream()
                                .filter(detail -> detail.getExecutionId().equals(args[0]))
                                .filter(detail -> detail.getStatus().equals(args[1]))
                                .toList();
                    }
                    if ("findByServiceAction".equals(method.getName())) {
                        return executionDetails.stream()
                                .filter(detail -> detail.getServiceAction().equals(args[0]))
                                .toList();
                    }
                    if ("findAll".equals(method.getName())) {
                        return executionDetails;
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
                    if ("deleteById".equals(method.getName()) || "delete".equals(method.getName())
                            || "deleteAllById".equals(method.getName()) || "deleteAll".equals(method.getName())
                            || "flush".equals(method.getName())) {
                        return null;
                    }
                    return defaultValue(method.getReturnType());
                }
        );
    }

    private Object defaultValue(Class<?> returnType) {
        if (returnType == Void.TYPE) {
            return null;
        }
        if (returnType == Boolean.TYPE) {
            return false;
        }
        if (returnType == Long.TYPE) {
            return 0L;
        }
        if (returnType == Integer.TYPE) {
            return 0;
        }
        if (returnType == Map.class) {
            return new LinkedHashMap<>();
        }
        return null;
    }
}

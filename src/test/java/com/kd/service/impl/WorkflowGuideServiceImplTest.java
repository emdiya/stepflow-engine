package com.kd.service.impl;

import com.kd.dto.WorkflowTestGuideResponse;
import com.kd.entity.WorkflowDetail;
import com.kd.repository.WorkflowDetailRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkflowGuideServiceImplTest {

    @Test
    void buildTestGuideIncludesWorkflowStepsForCreateUserInformation() {
        WorkflowGuideServiceImpl service = new WorkflowGuideServiceImpl(buildWorkflowDetailRepository(
                List.of(
                        workflowStep(1, "VALIDATE_REQUEST"),
                        workflowStep(2, "CHECK_VERIFIED_OTP"),
                        workflowStep(3, "HASH_PASSWORD"),
                        workflowStep(4, "CREATE_USER_RECORD"),
                        workflowStep(5, "CREATE_CUSTOMER_PROFILE")
                )
        ));

        WorkflowTestGuideResponse response = service.buildTestGuide("CREATE_USER_INFORMATION");

        assertEquals("CREATE_USER_INFORMATION", response.getWorkflowId());
        assertEquals("/api/v1/users/information", response.getEndpoint());
        assertEquals(5, response.getSteps().size());
        assertEquals("CHECK_VERIFIED_OTP", response.getSteps().get(1).getServiceAction());
        assertEquals("Request OTP first, verify OTP second, copy the returned access token, then execute POST /api/v1/users/information with Authorization: Bearer <token>.",
                response.getTestSteps().get(2));
        assertEquals("Password123", ((java.util.Map<?, ?>) ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("requestData")).get("password"));
    }

    @Test
    void buildTestGuideForRequestOtpUsesAuthEndpointAndOtpInterface() {
        WorkflowGuideServiceImpl service = new WorkflowGuideServiceImpl(buildWorkflowDetailRepository(
                List.of(
                        workflowStep("REQUEST_OTP", 1, "VALIDATE_REQUEST"),
                        workflowStep("REQUEST_OTP", 2, "VALIDATE_EMAIL"),
                        workflowStep("REQUEST_OTP", 3, "CHECK_DUPLICATE_EMAIL"),
                        workflowStep("REQUEST_OTP", 4, "GENERATE_OTP"),
                        workflowStep("REQUEST_OTP", 5, "SEND_OTP"),
                        workflowStep("REQUEST_OTP", 6, "SAVE_AUDIT_LOG")
                )
        ));

        WorkflowTestGuideResponse response = service.buildTestGuide("REQUEST_OTP");

        assertEquals("/api/v1/auth/request-otp", response.getEndpoint());
        assertEquals("RequestOtpWorkflow", ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("interfaceName"));
        assertEquals("REQUEST_OTP", ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("workflowId"));
        assertEquals("test2@example.com", ((java.util.Map<?, ?>) ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("requestData")).get("email"));
    }

    @Test
    void buildTestGuideForVerifyOtpUsesAuthEndpointAndVerifyInterface() {
        WorkflowGuideServiceImpl service = new WorkflowGuideServiceImpl(buildWorkflowDetailRepository(
                List.of(
                        workflowStep("VERIFY_OTP", 1, "VALIDATE_EMAIL"),
                        workflowStep("VERIFY_OTP", 2, "VERIFY_OTP"),
                        workflowStep("VERIFY_OTP", 3, "SAVE_AUDIT_LOG")
                )
        ));

        WorkflowTestGuideResponse response = service.buildTestGuide("VERIFY_OTP");

        assertEquals("/api/v1/auth/verify-otp", response.getEndpoint());
        assertEquals("VerifyOtpWorkflow", ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("interfaceName"));
        assertEquals("VERIFY_OTP", ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("workflowId"));
        assertEquals("123456", ((java.util.Map<?, ?>) ((java.util.Map<?, ?>) response.getSampleRequest().get("request")).get("requestData")).get("otp"));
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

    private WorkflowDetail workflowStep(int stepNumber, String serviceAction) {
        return workflowStep("CREATE_USER_INFORMATION", stepNumber, serviceAction);
    }

    private WorkflowDetail workflowStep(String workflowCode, int stepNumber, String serviceAction) {
        WorkflowDetail step = new WorkflowDetail();
        step.setWorkflowCode(workflowCode);
        step.setStepNumber(stepNumber);
        step.setMainStep("TEST");
        step.setSubStep(serviceAction);
        step.setServiceAction(serviceAction);
        step.setServiceType("INTERNAL");
        step.setIsRequired(true);
        step.setIsActive(true);
        return step;
    }
}

package com.kd.workflow.handler;

import com.kd.service.OtpService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class GenerateOtpHandler implements WorkflowStepHandler {

    private final OtpService otpService;

    public GenerateOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public String getServiceAction() {
        return "GENERATE_OTP";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String email = (String) context.getRequestData().get("email");
        String otpCode = otpService.generateOtp(email);

        context.getRuntimeData().put("email", email);
        context.getRuntimeData().put("otpCode", otpCode);

        return WorkflowStepResult.success();
    }
}

package com.kd.workflow.handler;

import com.kd.service.OtpService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class SendOtpHandler implements WorkflowStepHandler {

    private final OtpService otpService;

    public SendOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public String getServiceAction() {
        return "SEND_OTP";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String email = (String) context.getRequestData().get("email");
        String otpCode = (String) context.getRuntimeData().get("otpCode");

        if (otpCode == null || otpCode.isBlank()) {
            return WorkflowStepResult.failed(
                    "OTP_NOT_GENERATED",
                    "OTP must be generated before sending"
            );
        }

        otpService.sendOtp(email, otpCode);
        context.getRuntimeData().put("otpSent", true);

        return WorkflowStepResult.success();
    }
}

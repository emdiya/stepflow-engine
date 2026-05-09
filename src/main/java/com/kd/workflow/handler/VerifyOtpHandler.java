package com.kd.workflow.handler;

import com.kd.service.OtpService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class VerifyOtpHandler implements WorkflowStepHandler {

    private final OtpService otpService;

    public VerifyOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public String getServiceAction() {
        return "VERIFY_OTP";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        String email = (String) context.getRequestData().get("email");
        String otp = (String) context.getRequestData().get("otp");

        if (!otpService.verify(email, otp)) {
            return WorkflowStepResult.failed(
                    "OTP_INVALID",
                    "OTP is invalid or expired"
            );
        }

        context.getRuntimeData().put("email", email);
        context.getRuntimeData().put("otpVerified", true);

        return WorkflowStepResult.success();
    }
}

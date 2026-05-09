package com.kd.workflow.handler;

import com.kd.service.OtpService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class CheckVerifiedOtpHandler implements WorkflowStepHandler {

    private final OtpService otpService;

    public CheckVerifiedOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public String getServiceAction() {
        return "CHECK_VERIFIED_OTP";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String email = (String) context.getRequestData().get("email");

        if (!otpService.isVerified(email)) {
            return WorkflowStepResult.failed(
                    "OTP_NOT_VERIFIED",
                    "OTP must be verified before creating the user"
            );
        }

        context.getRuntimeData().put("email", email);
        context.getRuntimeData().put("otpVerified", true);
        return WorkflowStepResult.success();
    }
}

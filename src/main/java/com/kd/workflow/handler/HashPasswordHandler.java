package com.kd.workflow.handler;

import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class HashPasswordHandler implements WorkflowStepHandler {

    @Override
    public String getServiceAction() {
        return "HASH_PASSWORD";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String password = (String) context.getRequestData().get("password");

        if (password == null || password.isBlank()) {
            return WorkflowStepResult.failed(
                    "PASSWORD_REQUIRED",
                    "Password is required"
            );
        }

        context.getRuntimeData().put("passwordHash", hash(password));
        return WorkflowStepResult.success();
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte current : bytes) {
                builder.append(String.format("%02x", current));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available", ex);
        }
    }
}

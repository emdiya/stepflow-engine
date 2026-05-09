package com.kd.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WorkflowInterfaceName {
    CREATE_USER_INFORMATION_WORKFLOW("CreateUserInformationWorkflow", "CREATE_USER_INFORMATION"),
    REQUEST_OTP_WORKFLOW("RequestOtpWorkflow", "REQUEST_OTP"),
    VERIFY_OTP_WORKFLOW("VerifyOtpWorkflow", "VERIFY_OTP");

    private final String value;
    private final String workflowId;

    WorkflowInterfaceName(String value, String workflowId) {
        this.value = value;
        this.workflowId = workflowId;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public boolean supportsWorkflowId(String workflowId) {
        return this.workflowId.equals(workflowId);
    }

    @JsonCreator
    public static WorkflowInterfaceName fromValue(String value) {
        for (WorkflowInterfaceName interfaceName : values()) {
            if (interfaceName.value.equals(value)) {
                return interfaceName;
            }
        }

        throw new IllegalArgumentException("Unsupported interfaceName: " + value);
    }
}

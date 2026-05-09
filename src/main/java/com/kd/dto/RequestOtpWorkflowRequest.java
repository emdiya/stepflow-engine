package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RequestOtpWorkflowRequest {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private WorkflowRequest<RequestOtpRequest> request;
}

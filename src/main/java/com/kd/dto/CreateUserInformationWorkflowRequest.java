package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CreateUserInformationWorkflowRequest {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private WorkflowRequest<CreateUserRequest> request;
}

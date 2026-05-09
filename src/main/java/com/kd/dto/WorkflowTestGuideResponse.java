package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class WorkflowTestGuideResponse {

    @Schema(example = "CREATE_USER_INFORMATION")
    private String workflowId;

    @Schema(example = "/api/v1/users/information")
    private String endpoint;

    @Schema(example = "POST")
    private String method;

    @Schema(example = "/swagger-ui.html")
    private String swaggerUiUrl;

    @Schema(example = "/v3/api-docs")
    private String apiDocsUrl;

    private List<WorkflowStepView> steps;

    @Schema(
            description = "Ordered steps to test the workflow from Swagger UI",
            example = "[\"Open /swagger-ui.html\",\"Review workflow steps\",\"Execute POST /api/v1/users/information with Authorization Bearer token\"]"
    )
    private List<String> testSteps;

    @Schema(description = "Sample request body for quick Swagger testing")
    private Map<String, Object> sampleRequest;
}

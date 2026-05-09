package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowStepView {

    @Schema(example = "1")
    private Integer stepNumber;

    @Schema(example = "VALIDATION")
    private String mainStep;

    @Schema(example = "Validate Request")
    private String subStep;

    @Schema(example = "VALIDATE_REQUEST")
    private String serviceAction;

    @Schema(example = "true")
    private Boolean required;

    @Schema(example = "true")
    private Boolean active;
}

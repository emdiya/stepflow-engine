package com.kd.controller;

import com.kd.config.OpenApiExamples;
import com.kd.dto.WorkflowTestGuideResponse;
import com.kd.service.WorkflowGuideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workflows")
@Tag(name = "Workflow Guide")
public class WorkflowGuideController {

    private final WorkflowGuideService workflowGuideService;

    public WorkflowGuideController(WorkflowGuideService workflowGuideService) {
        this.workflowGuideService = workflowGuideService;
    }

    @GetMapping("/{workflowId}/test-guide")
    @Operation(
            summary = "Get workflow test guide",
            description = "Returns the active workflow steps and a sample request so the workflow can be tested directly from Swagger UI.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Workflow guide loaded",
                            content = @Content(
                                    schema = @Schema(implementation = WorkflowTestGuideResponse.class),
                                    examples = @ExampleObject(value = OpenApiExamples.WORKFLOW_TEST_GUIDE_RESPONSE)
                            )
                    )
            }
    )
    public ResponseEntity<WorkflowTestGuideResponse> getWorkflowTestGuide(@PathVariable String workflowId) {
        return ResponseEntity.ok(workflowGuideService.buildTestGuide(workflowId));
    }
}

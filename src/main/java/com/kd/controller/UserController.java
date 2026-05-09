package com.kd.controller;

import com.kd.config.OpenApiExamples;
import com.kd.dto.CreateUserInformationWorkflowRequest;
import com.kd.service.UserWorkflowService;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.CreateUserResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Information")
public class UserController {

    private final UserWorkflowService userWorkflowService;

    public UserController(UserWorkflowService userWorkflowService) {
        this.userWorkflowService = userWorkflowService;
    }

    @PostMapping("/information")
    @Operation(
            summary = "Create User Information",
            description = "Runs the CREATE_USER_INFORMATION workflow using the request envelope. Call verify-otp first, then pass the returned Bearer token in the Authorization header.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = CreateUserInformationWorkflowRequest.class),
                            examples = @ExampleObject(value = OpenApiExamples.CREATE_USER_REQUEST)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Workflow executed"),
                    @ApiResponse(responseCode = "400", description = "Invalid request format")
            }
    )
    public ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> createUserInformation(
            @RequestBody CreateUserInformationWorkflowRequest body,
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        return userWorkflowService.createUserInformation(body, authorizationHeader);
    }
}

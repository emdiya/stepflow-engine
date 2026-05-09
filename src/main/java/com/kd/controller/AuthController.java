package com.kd.controller;

import com.kd.config.OpenApiExamples;
import com.kd.dto.RequestOtpWorkflowRequest;
import com.kd.dto.VerifyOtpWorkflowRequest;
import com.kd.service.AuthWorkflowService;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.RequestOtpResponseData;
import com.kd.wrapper.VerifyOtpResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthWorkflowService authWorkflowService;

    public AuthController(AuthWorkflowService authWorkflowService) {
        this.authWorkflowService = authWorkflowService;
    }

    @PostMapping("/request-otp")
    @Operation(
            summary = "Request OTP",
            description = "Runs the REQUEST_OTP workflow using the request envelope. This endpoint only requires the target email address.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = RequestOtpWorkflowRequest.class),
                            examples = @ExampleObject(value = OpenApiExamples.REQUEST_OTP_REQUEST)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "OTP requested"),
                    @ApiResponse(responseCode = "400", description = "Invalid request format")
            }
    )
    public ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> requestOtp(
            @RequestBody RequestOtpWorkflowRequest body
    ) {
        return authWorkflowService.requestOtp(body);
    }

    @PostMapping("/verify-otp")
    @Operation(
            summary = "Verify OTP",
            description = "Runs the VERIFY_OTP workflow using the request envelope. Call this after request-otp and before create-user.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = VerifyOtpWorkflowRequest.class),
                            examples = @ExampleObject(value = OpenApiExamples.VERIFY_OTP_REQUEST)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "OTP verified"),
                    @ApiResponse(responseCode = "400", description = "Invalid request format")
            }
    )
    public ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> verifyOtp(
            @RequestBody VerifyOtpWorkflowRequest body
    ) {
        return authWorkflowService.verifyOtp(body);
    }
}

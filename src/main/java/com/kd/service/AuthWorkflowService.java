package com.kd.service;

import com.kd.dto.RequestOtpWorkflowRequest;
import com.kd.dto.VerifyOtpWorkflowRequest;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.RequestOtpResponseData;
import com.kd.wrapper.VerifyOtpResponseData;
import org.springframework.http.ResponseEntity;

public interface AuthWorkflowService {

    ResponseEntity<ApiResponseWrapper<RequestOtpResponseData>> requestOtp(RequestOtpWorkflowRequest body);

    ResponseEntity<ApiResponseWrapper<VerifyOtpResponseData>> verifyOtp(VerifyOtpWorkflowRequest body);
}

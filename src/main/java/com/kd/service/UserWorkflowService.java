package com.kd.service;

import com.kd.dto.CreateUserInformationWorkflowRequest;
import com.kd.wrapper.ApiResponseWrapper;
import com.kd.wrapper.CreateUserResponseData;
import org.springframework.http.ResponseEntity;

public interface UserWorkflowService {

    ResponseEntity<ApiResponseWrapper<CreateUserResponseData>> createUserInformation(
            CreateUserInformationWorkflowRequest body,
            String authorizationHeader
    );
}

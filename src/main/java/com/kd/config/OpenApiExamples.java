package com.kd.config;

public final class OpenApiExamples {

    private OpenApiExamples() {
    }

    public static final String CREATE_USER_REQUEST = """
            {
              "request": {
                "interfaceName": "CreateUserInformationWorkflow",
                "workflowId": "CREATE_USER_INFORMATION",
                "appId": "STEPFLOW",
                "userId": "SYSTEM",
                "requestId": "REQ-20260507185000",
                "deviceId": "WEB",
                "channel": "WEB",
                "requestData": {
                  "fullName": "Kai Dara",
                  "phoneNumber": "012345678",
                  "dateOfBirth": "1995-08-21",
                  "gender": "MALE",
                  "address": "Phnom Penh",
                  "occupation": "Engineer",
                  "customerType": "INDIVIDUAL",
                  "password": "Password123"
                },
                "metadata": {
                  "ipAddress": "127.0.0.1",
                  "platform": "WEB",
                  "appVersion": "1.0.0"
                }
              }
            }
            """;

    public static final String REQUEST_OTP_REQUEST = """
            {
              "request": {
                "interfaceName": "RequestOtpWorkflow",
                "workflowId": "REQUEST_OTP",
                "appId": "STEPFLOW",
                "userId": "SYSTEM",
                "requestId": "REQ-20260507223000",
                "deviceId": "WEB",
                "channel": "WEB",
                "requestData": {
                  "email": "test2@example.com"
                },
                "metadata": {
                  "ipAddress": "127.0.0.1",
                  "platform": "WEB",
                  "appVersion": "1.0.0"
                }
              }
            }
            """;

    public static final String VERIFY_OTP_REQUEST = """
            {
              "request": {
                "interfaceName": "VerifyOtpWorkflow",
                "workflowId": "VERIFY_OTP",
                "appId": "STEPFLOW",
                "userId": "SYSTEM",
                "requestId": "REQ-20260508001000",
                "deviceId": "WEB",
                "channel": "WEB",
                "requestData": {
                  "email": "test2@example.com",
                  "otp": "123456"
                },
                "metadata": {
                  "ipAddress": "127.0.0.1",
                  "platform": "WEB",
                  "appVersion": "1.0.0"
                }
              }
            }
            """;

    public static final String WORKFLOW_TEST_GUIDE_RESPONSE = """
            {
              "workflowId": "CREATE_USER_INFORMATION",
              "endpoint": "/api/v1/users/information",
              "method": "POST",
              "swaggerUiUrl": "/swagger-ui.html",
              "apiDocsUrl": "/v3/api-docs",
              "steps": [
                {
                  "stepNumber": 1,
                  "mainStep": "VALIDATION",
                  "subStep": "Validate Request",
                  "serviceAction": "VALIDATE_REQUEST",
                  "required": true,
                  "active": true
                }
              ],
              "testSteps": [
                "Open /swagger-ui.html and expand the Workflow Guide section.",
                "Call GET /api/v1/workflows/CREATE_USER_INFORMATION/test-guide to inspect the active workflow steps.",
                "Request OTP first, verify OTP second, copy the returned access token, then execute POST /api/v1/users/information with Authorization: Bearer <token>."
              ],
              "sampleRequest": {
                "request": {
                  "interfaceName": "CreateUserInformationWorkflow",
                  "workflowId": "CREATE_USER_INFORMATION",
                  "appId": "STEPFLOW",
                  "userId": "SYSTEM",
                  "requestId": "REQ-20260507185000",
                  "deviceId": "WEB",
                  "channel": "WEB",
                  "requestData": {
                    "fullName": "Kai Dara",
                    "phoneNumber": "012345678",
                    "dateOfBirth": "1995-08-21",
                    "gender": "MALE",
                    "address": "Phnom Penh",
                    "occupation": "Engineer",
                    "customerType": "INDIVIDUAL",
                    "password": "Password123"
                  },
                  "metadata": {
                    "ipAddress": "127.0.0.1",
                    "platform": "WEB",
                    "appVersion": "1.0.0"
                  }
                }
              }
            }
            """;
}

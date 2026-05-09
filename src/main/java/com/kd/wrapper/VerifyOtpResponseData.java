package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyOtpResponseData {

    private String email;

    private boolean otpVerified;

    private String accessToken;
}

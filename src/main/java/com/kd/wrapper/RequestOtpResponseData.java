package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RequestOtpResponseData {

    private String email;

    private boolean otpSent;

    private String otpCode;
}

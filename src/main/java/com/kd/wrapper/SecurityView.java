package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SecurityView {

    private boolean otpVerified;
}

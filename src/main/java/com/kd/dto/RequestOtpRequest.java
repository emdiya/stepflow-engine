package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RequestOtpRequest {

    @Schema(example = "test2@example.com")
    private String email;
}

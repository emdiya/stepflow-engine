package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResponseStatus {

    private boolean success;

    private String code;

    private String message;
}

package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponseWrapper<T> {

    private ResponseHeader header;

    private ResponseStatus status;

    private T data;
}

package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResponseHeader {

    private String requestId;

    private String executionId;

    private String timestamp;

    private String appId;

    private String interfaceName;

    private String channel;

    private String deviceId;
}

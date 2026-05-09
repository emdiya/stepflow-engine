package com.kd.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CustomLogger {

    public enum LogLevel {
        TRACE,
        DEBUG,
        INFO,
        WARN,
        ERROR
    }

    private static final Logger log = LoggerFactory.getLogger(CustomLogger.class);

    public void logRequest(
            LogLevel level,
            String action,
            String requestId,
            String workflowId,
            String interfaceName,
            String appId,
            String userId,
            String channel,
            String deviceId,
            Map<String, Object> requestData,
            Map<String, Object> metadata
    ) {
        switch (level) {
            case TRACE -> log.trace(
                    "{}: requestId={}, workflowId={}, interfaceName={}, appId={}, userId={}, channel={}, deviceId={}, requestData={}, metadata={}",
                    action,
                    requestId,
                    workflowId,
                    interfaceName,
                    appId,
                    userId,
                    channel,
                    deviceId,
                    requestData,
                    metadata
            );
            case DEBUG -> log.debug(
                    "{}: requestId={}, workflowId={}, interfaceName={}, appId={}, userId={}, channel={}, deviceId={}, requestData={}, metadata={}",
                    action,
                    requestId,
                    workflowId,
                    interfaceName,
                    appId,
                    userId,
                    channel,
                    deviceId,
                    requestData,
                    metadata
            );
            case INFO -> log.info(
                    "{}: requestId={}, workflowId={}, interfaceName={}, appId={}, userId={}, channel={}, deviceId={}, requestData={}, metadata={}",
                    action,
                    requestId,
                    workflowId,
                    interfaceName,
                    appId,
                    userId,
                    channel,
                    deviceId,
                    requestData,
                    metadata
            );
            case WARN -> log.warn(
                    "{}: requestId={}, workflowId={}, interfaceName={}, appId={}, userId={}, channel={}, deviceId={}, requestData={}, metadata={}",
                    action,
                    requestId,
                    workflowId,
                    interfaceName,
                    appId,
                    userId,
                    channel,
                    deviceId,
                    requestData,
                    metadata
            );
            case ERROR -> log.error(
                    "{}: requestId={}, workflowId={}, interfaceName={}, appId={}, userId={}, channel={}, deviceId={}, requestData={}, metadata={}",
                    action,
                    requestId,
                    workflowId,
                    interfaceName,
                    appId,
                    userId,
                    channel,
                    deviceId,
                    requestData,
                    metadata
            );
        }
    }
}

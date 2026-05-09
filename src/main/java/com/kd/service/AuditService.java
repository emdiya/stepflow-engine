package com.kd.service;

import org.springframework.stereotype.Service;

@Service
public class AuditService {

    public void save(String executionId, String action) {
        System.out.println("AUDIT: " + executionId + " - " + action);
    }
}
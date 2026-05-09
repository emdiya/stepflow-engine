package com.kd.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    private final Map<String, String> emailByToken = new ConcurrentHashMap<>();

    public String issueToken(String email) {
        String token = "TKN-" + UUID.randomUUID();
        emailByToken.put(token, email);
        return token;
    }

    public boolean isValid(String token) {
        return token != null && emailByToken.containsKey(token);
    }

    public String resolveEmail(String token) {
        return emailByToken.get(token);
    }
}

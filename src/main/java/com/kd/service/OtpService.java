package com.kd.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final Map<String, String> otpByEmail = new ConcurrentHashMap<>();
    private final Map<String, Boolean> verifiedByEmail = new ConcurrentHashMap<>();

    public String generateOtp(String email) {
        String otp = "123456";
        otpByEmail.put(email, otp);
        verifiedByEmail.remove(email);
        return otp;
    }

    public void sendOtp(String email, String otp) {
        System.out.println("OTP sent to " + email + ": " + otp);
    }

    public boolean verify(String email, String otp) {
        boolean verified = otp != null && otp.equals(otpByEmail.get(email));

        if (verified) {
            verifiedByEmail.put(email, true);
        }

        return verified;
    }

    public boolean isVerified(String email) {
        return Boolean.TRUE.equals(verifiedByEmail.get(email));
    }

    public void clearVerification(String email) {
        verifiedByEmail.remove(email);
    }
}

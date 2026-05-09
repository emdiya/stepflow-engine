package com.kd.service;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileRecord {

    private Long userId;

    private String email;

    private String passwordHash;

    private String fullName;

    private String phoneNumber;

    private String dateOfBirth;

    private String gender;

    private String address;

    private String occupation;

    private String customerType;

    private String status;
}

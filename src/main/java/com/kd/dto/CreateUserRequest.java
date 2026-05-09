package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CreateUserRequest {

    @Schema(example = "test2@example.com")
    private String email;

    @Schema(example = "Kai Dara")
    private String fullName;

    @Schema(example = "012345678")
    private String phoneNumber;

    @Schema(example = "1995-08-21")
    private String dateOfBirth;

    @Schema(example = "MALE")
    private String gender;

    @Schema(example = "Phnom Penh")
    private String address;

    @Schema(example = "Engineer")
    private String occupation;

    @Schema(example = "INDIVIDUAL")
    private String customerType;

    @Schema(example = "Password123")
    private String password;
}

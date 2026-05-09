package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerInfoView {

    private String fullName;

    private String phoneNumber;

    private String dateOfBirth;

    private String gender;

    private String address;

    private String occupation;

    private String customerType;
}

package com.kd.wrapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateUserResponseData {

    private UserView user;

    private CustomerInfoView customerInfo;

    private SecurityView security;
}

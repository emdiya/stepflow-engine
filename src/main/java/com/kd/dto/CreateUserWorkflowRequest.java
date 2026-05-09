package com.kd.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Data;

@Deprecated
@Data
@EqualsAndHashCode(callSuper = true)
public class CreateUserWorkflowRequest extends CreateUserInformationWorkflowRequest {
}

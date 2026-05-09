package com.kd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "workflow_detail")
@Getter
@Setter
public class WorkflowDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_code")
    private String workflowCode;

    @Column(name = "step_number")
    private Integer stepNumber;

    @Column(name = "main_step")
    private String mainStep;

    @Column(name = "sub_step")
    private String subStep;

    @Column(name = "service_action")
    private String serviceAction;

    @Column(name = "service_type")
    private String serviceType;

    @Column(name = "is_required")
    private Boolean isRequired = true;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
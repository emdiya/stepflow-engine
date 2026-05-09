package com.kd.service;

import com.kd.dto.WorkflowTestGuideResponse;

public interface WorkflowGuideService {

    WorkflowTestGuideResponse buildTestGuide(String workflowId);
}

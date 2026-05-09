package com.kd.workflow.handler;

import com.kd.service.AuditService;
import com.kd.workflow.WorkflowContext;
import com.kd.workflow.WorkflowStepHandler;
import com.kd.workflow.WorkflowStepResult;
import org.springframework.stereotype.Service;

@Service
public class SaveAuditLogHandler implements WorkflowStepHandler {

    private final AuditService auditService;

    public SaveAuditLogHandler(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public String getServiceAction() {
        return "SAVE_AUDIT_LOG";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {

        auditService.save(
                context.getExecutionId(),
                context.getWorkflowCode()
        );

        return WorkflowStepResult.success();
    }
}

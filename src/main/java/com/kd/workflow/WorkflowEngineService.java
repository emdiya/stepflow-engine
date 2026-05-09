package com.kd.workflow;

import com.kd.dto.WorkflowResponse;
import com.kd.entity.WorkflowDetail;
import com.kd.entity.WorkflowExecution;
import com.kd.entity.WorkflowExecutionDetail;
import com.kd.repository.WorkflowDetailRepository;
import com.kd.repository.WorkflowExecutionDetailRepository;
import com.kd.repository.WorkflowExecutionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkflowEngineService {

    private final WorkflowDetailRepository workflowDetailRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final WorkflowExecutionDetailRepository executionDetailRepository;
    private final Map<String, WorkflowStepHandler> handlerMap;

    public WorkflowEngineService(
            WorkflowDetailRepository workflowDetailRepository,
            WorkflowExecutionRepository executionRepository,
            WorkflowExecutionDetailRepository executionDetailRepository,
            List<WorkflowStepHandler> handlers
    ) {
        this.workflowDetailRepository = workflowDetailRepository;
        this.executionRepository = executionRepository;
        this.executionDetailRepository = executionDetailRepository;
        this.handlerMap = handlers.stream()
                .collect(Collectors.toMap(
                        WorkflowStepHandler::getServiceAction,
                        Function.identity()
                ));
    }

    public WorkflowResponse execute(String workflowCode, Map<String, Object> requestData) {

        String executionId = "EXE-" + UUID.randomUUID();

        WorkflowContext context = WorkflowContext.builder()
                .executionId(executionId)
                .workflowCode(workflowCode)
                .requestData(requestData)
                .runtimeData(new HashMap<>())
                .build();

        WorkflowExecution execution = new WorkflowExecution();
        execution.setExecutionId(executionId);
        execution.setWorkflowCode(workflowCode);
        execution.setStatus("PROCESSING");
        execution.setStartedAt(LocalDateTime.now());
        executionRepository.save(execution);

        List<WorkflowDetail> steps =
                workflowDetailRepository.findByWorkflowCodeAndIsActiveOrderByStepNumberAsc(
                        workflowCode,
                        true
                );

        for (WorkflowDetail step : steps) {

            execution.setCurrentStepNumber(step.getStepNumber());
            executionRepository.save(execution);

            WorkflowExecutionDetail detail = new WorkflowExecutionDetail();
            detail.setExecutionId(executionId);
            detail.setStepNumber(step.getStepNumber());
            detail.setMainStep(step.getMainStep());
            detail.setSubStep(step.getSubStep());
            detail.setServiceAction(step.getServiceAction());
            detail.setStatus("PROCESSING");
            detail.setStartedAt(LocalDateTime.now());
            executionDetailRepository.save(detail);

            WorkflowStepHandler handler = handlerMap.get(step.getServiceAction());

            if (handler == null) {
                return failExecution(
                        execution,
                        detail,
                        step,
                        "HANDLER_NOT_FOUND",
                        "No handler found for " + step.getServiceAction()
                );
            }

            try {
                WorkflowStepResult result = handler.execute(context);

                if (!result.isSuccess()) {
                    return failExecution(
                            execution,
                            detail,
                            step,
                            result.getErrorCode(),
                            result.getErrorMessage()
                    );
                }

                detail.setStatus("SUCCESS");
                detail.setCompletedAt(LocalDateTime.now());
                executionDetailRepository.save(detail);

            } catch (Exception ex) {
                return failExecution(
                        execution,
                        detail,
                        step,
                        "SYSTEM_ERROR",
                        ex.getMessage()
                );
            }
        }

        execution.setStatus("SUCCESS");
        execution.setCompletedAt(LocalDateTime.now());
        executionRepository.save(execution);

        return WorkflowResponse.success(
                executionId,
                context.getRuntimeData()
        );
    }

    private WorkflowResponse failExecution(
            WorkflowExecution execution,
            WorkflowExecutionDetail detail,
            WorkflowDetail step,
            String errorCode,
            String errorMessage
    ) {
        detail.setStatus("FAILED");
        detail.setErrorCode(errorCode);
        detail.setErrorMessage(errorMessage);
        detail.setCompletedAt(LocalDateTime.now());
        executionDetailRepository.save(detail);

        execution.setStatus("FAILED");
        execution.setFailedStepNumber(step.getStepNumber());
        execution.setErrorCode(errorCode);
        execution.setErrorMessage(errorMessage);
        execution.setCompletedAt(LocalDateTime.now());
        executionRepository.save(execution);

        return WorkflowResponse.failed(
                execution.getExecutionId(),
                step.getStepNumber(),
                step.getMainStep(),
                step.getSubStep(),
                errorCode,
                errorMessage
        );
    }
}
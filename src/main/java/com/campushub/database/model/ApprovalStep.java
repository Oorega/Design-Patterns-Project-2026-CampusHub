
package com.campushub.database.model;

import java.time.LocalDateTime;

public class ApprovalStep {

    private int stepId;
    private int approvalId;
    private int stepOrder;
    private Integer approverId;
    private String status;
    private LocalDateTime decisionTime;

    public ApprovalStep(int stepId, int approvalId, int stepOrder,
                        Integer approverId, String status,
                        LocalDateTime decisionTime) {
        this.stepId = stepId;
        this.approvalId = approvalId;
        this.stepOrder = stepOrder;
        this.approverId = approverId;
        this.status = status;
        this.decisionTime = decisionTime;
    }

    public int getStepId() {
        return stepId;
    }

    public int getApprovalId() {
        return approvalId;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public Integer getApproverId() {
        return approverId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDecisionTime() {
        return decisionTime;
    }
}

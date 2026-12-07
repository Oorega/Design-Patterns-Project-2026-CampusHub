package com.campushub.approval;

import java.util.List;

public class ApprovalPlan {
    private final String rejection;
    private final List<String> steps;

    private ApprovalPlan(String rejection, List<String> steps) {
        this.rejection = rejection;
        this.steps = steps;
    }

    public static ApprovalPlan rejected(String reason) {
        return new ApprovalPlan(reason, List.of());
    }

    public static ApprovalPlan approved(List<String> steps) {
        return new ApprovalPlan(null, List.copyOf(steps));
    }

    public boolean isRejected() { return rejection != null; }
    public String getRejection() { return rejection; }
    public List<String> getSteps() { return steps; }
    public boolean needsApproval() { return !steps.isEmpty(); }
}
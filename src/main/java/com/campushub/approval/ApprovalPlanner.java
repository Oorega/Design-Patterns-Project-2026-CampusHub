package com.campushub.approval;

import java.util.ArrayList;
import java.util.List;

public class ApprovalPlanner {

    private final ApprovalHandler chain;

    public ApprovalPlanner() {
        ApprovalHandler eligibility = new EligibilityHandler();
        eligibility.setNext(new SafetyReviewHandler())
                   .setNext(new AdminApprovalHandler());
        this.chain = eligibility;
    }

    public ApprovalPlan plan(ApprovalContext ctx) {
        List<String> steps = new ArrayList<>();
        ApprovalResult result = chain.handle(ctx);
        while (result.getStatus() == ApprovalResult.Status.PENDING) {
            steps.add(result.getStoppedAt());
            result = chain.resumeAfter(result.getStoppedAt(), ctx);
        }
        if (result.getStatus() == ApprovalResult.Status.REJECTED) {
            return ApprovalPlan.rejected(result.getReason());
        }
        return ApprovalPlan.approved(steps);
    }
}
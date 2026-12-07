package com.campushub.approval;

public class SafetyReviewHandler extends ApprovalHandler {

    @Override
    public String stepName() { return "SAFETY_REVIEW"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        if (!ctx.isSafetyReviewNeeded()) return ApprovalResult.passed();
        return ApprovalResult.pending("Awaiting safety review");
    }
}
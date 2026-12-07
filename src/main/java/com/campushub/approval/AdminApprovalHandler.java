package com.campushub.approval;

public class AdminApprovalHandler extends ApprovalHandler {

    @Override
    public String stepName() { return "ADMIN_APPROVAL"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        if (!ctx.isAdminApprovalNeeded()) return ApprovalResult.passed();
        return ApprovalResult.pending("Awaiting facility manager approval");
    }
}
package com.campushub.approval;

public class AdminApprovalHandler extends ApprovalHandler {
    @Override
    public String stepName() { return "ADMIN_APPROVAL"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        if (!ctx.requiresAdminApproval()) return ApprovalResult.passed();
        return ApprovalResult.pending("Awaiting administrator approval");
    }
}
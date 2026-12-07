package com.campushub.approval;

public class EligibilityHandler extends ApprovalHandler {

    @Override
    public String stepName() { return "ELIGIBILITY"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        if (ctx.getMaxHoursForRole() > 0 && ctx.getDurationHours() > ctx.getMaxHoursForRole())
            return ApprovalResult.rejected("Exceeds the booking time limit for your role (" + ctx.getMaxHoursForRole() + "h)");
        if (ctx.isTrainingRequired() && !ctx.isTrainingValid())
            return ApprovalResult.rejected("Valid safety training is required for this resource");
        return ApprovalResult.passed();
    }
}
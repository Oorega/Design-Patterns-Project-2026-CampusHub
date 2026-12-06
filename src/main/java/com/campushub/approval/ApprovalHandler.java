package com.campushub.approval;

public abstract class ApprovalHandler {
    private ApprovalHandler next;

    public abstract String stepName();
    protected abstract ApprovalResult check(ApprovalContext ctx);

    public ApprovalHandler setNext(ApprovalHandler next) {
        this.next = next;
        return next;
    }

    public final ApprovalResult handle(ApprovalContext ctx) {
        ApprovalResult r = check(ctx).at(stepName());
        if (r.isFinal() || next == null) return r;
        return next.handle(ctx);
    }

    public final ApprovalResult resumeAfter(String stepName, ApprovalContext ctx) {
        ApprovalHandler h = this;
        while (h != null && !h.stepName().equals(stepName)) h = h.next;
        if (h == null) throw new IllegalArgumentException("Unknown step: " + stepName);
        return h.next == null ? ApprovalResult.passed() : h.next.handle(ctx);
    }
}
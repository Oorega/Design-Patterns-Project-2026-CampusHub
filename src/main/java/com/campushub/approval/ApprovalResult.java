package com.campushub.approval;

public class ApprovalResult {
    public enum Status { PASSED, REJECTED, PENDING }

    private final Status status;
    private final String reason;
    private final String stoppedAt;

    private ApprovalResult(Status status, String reason, String stoppedAt) {
        this.status = status;
        this.reason = reason;
        this.stoppedAt = stoppedAt;
    }

    public static ApprovalResult passed() { return new ApprovalResult(Status.PASSED, null, null); }
    public static ApprovalResult rejected(String r) { return new ApprovalResult(Status.REJECTED, r, null); }
    public static ApprovalResult pending(String r) { return new ApprovalResult(Status.PENDING, r, null); }

    public ApprovalResult at(String step) { return new ApprovalResult(status, reason, step); }

    public boolean isFinal() { return status != Status.PASSED; }
    public Status getStatus() { return status; }
    public String getReason() { return reason; }
    public String getStoppedAt() { return stoppedAt; }
}
package com.campushub.approval;

public class ApprovalContext {
    private final double durationHours;
    private final int maxHoursForRole;
    private final boolean trainingRequired;
    private final boolean trainingValid;
    private final boolean safetyReviewNeeded;
    private final boolean adminApprovalNeeded;

    public ApprovalContext(double durationHours, int maxHoursForRole, boolean trainingRequired,
                           boolean trainingValid, boolean safetyReviewNeeded, boolean adminApprovalNeeded) {
        this.durationHours = durationHours;
        this.maxHoursForRole = maxHoursForRole;
        this.trainingRequired = trainingRequired;
        this.trainingValid = trainingValid;
        this.safetyReviewNeeded = safetyReviewNeeded;
        this.adminApprovalNeeded = adminApprovalNeeded;
    }

    public double getDurationHours() { return durationHours; }
    public int getMaxHoursForRole() { return maxHoursForRole; }
    public boolean isTrainingRequired() { return trainingRequired; }
    public boolean isTrainingValid() { return trainingValid; }
    public boolean isSafetyReviewNeeded() { return safetyReviewNeeded; }
    public boolean isAdminApprovalNeeded() { return adminApprovalNeeded; }
}
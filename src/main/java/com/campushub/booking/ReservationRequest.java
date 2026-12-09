package com.campushub.booking;

import java.awt.image.Kernel;
import java.time.LocalDateTime;

public class ReservationRequest {

    private int userId;
    private int resourceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose = "";
    private boolean safetyReviewNeeded = false;
    private boolean adminApprovalNeeded = false;

    public void setUserId(int userId) { this.userId = userId; }
    public void setResourceId(int resourceId) { this.resourceId = resourceId; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setSafetyReviewNeeded(boolean value) { this.safetyReviewNeeded = value; }
    public void setAdminApprovalNeeded(boolean value) { this.adminApprovalNeeded = value; }

    public int getUserId() { return userId; }
    public int getResourceId() { return resourceId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getPurpose() { return purpose; }
    public boolean isSafetyReviewNeeded() { return safetyReviewNeeded; }
    public boolean isAdminApprovalNeeded() { return adminApprovalNeeded; }

    public double getDurationHours() {
        return java.time.Duration.between(startTime, endTime).toMinutes() / 60.0;
    }
}

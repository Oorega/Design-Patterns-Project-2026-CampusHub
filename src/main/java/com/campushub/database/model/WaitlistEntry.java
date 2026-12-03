
package com.campushub.database.model;

import java.time.LocalDateTime;

public class WaitlistEntry {

    private int waitlistId;
    private int userId;
    private int resourceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime joinedAt;
    private String status;

    public WaitlistEntry(int waitlistId, int userId, int resourceId,
                         LocalDateTime startTime, LocalDateTime endTime,
                         LocalDateTime joinedAt, String status) {
        this.waitlistId = waitlistId;
        this.userId = userId;
        this.resourceId = resourceId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.joinedAt = joinedAt;
        this.status = status;
    }

    public int getWaitlistId() {
        return waitlistId;
    }

    public int getUserId() {
        return userId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public String getStatus() {
        return status;
    }
}

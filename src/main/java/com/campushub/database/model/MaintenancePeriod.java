
package com.campushub.database.model;

import java.time.LocalDateTime;

public class MaintenancePeriod {

    private int maintenanceId;
    private Integer buildingId;
    private Integer resourceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;

    public MaintenancePeriod(int maintenanceId, Integer buildingId,
                             Integer resourceId, LocalDateTime startTime,
                             LocalDateTime endTime, String reason) {
        this.maintenanceId = maintenanceId;
        this.buildingId = buildingId;
        this.resourceId = resourceId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
    }

    public int getMaintenanceId() {
        return maintenanceId;
    }

    public Integer getBuildingId() {
        return buildingId;
    }

    public Integer getResourceId() {
        return resourceId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getReason() {
        return reason;
    }
}

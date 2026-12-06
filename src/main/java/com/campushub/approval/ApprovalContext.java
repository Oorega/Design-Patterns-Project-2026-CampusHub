package com.campushub.approval;

import com.campushub.database.model.Reservation;
import java.time.Duration;

public class ApprovalContext {
    private final Reservation reservation;
    private final int userId;
    private final int resourceId;
    private final boolean lab;
    private final boolean requiresAdminApproval;
    private final int maxHoursForRole;

    public ApprovalContext(Reservation reservation, int userId, int resourceId,
                           boolean lab, boolean requiresAdminApproval, int maxHoursForRole) {
        this.reservation = reservation;
        this.userId = userId;
        this.resourceId = resourceId;
        this.lab = lab;
        this.requiresAdminApproval = requiresAdminApproval;
        this.maxHoursForRole = maxHoursForRole;
    }

    public Reservation getReservation() { return reservation; }
    public int getUserId() { return userId; }
    public int getResourceId() { return resourceId; }
    public boolean isLab() { return lab; }
    public boolean requiresAdminApproval() { return requiresAdminApproval; }
    public int getMaxHoursForRole() { return maxHoursForRole; }

    public long getDurationHours() {
        return Duration.between(reservation.getStartTime(), reservation.getEndTime()).toHours();
    }
}
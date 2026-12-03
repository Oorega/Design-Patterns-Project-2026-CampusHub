
package com.campushub.database.model;

import java.time.LocalDateTime;

public class ApprovalRequest {

    private int approvalId;
    private int reservationId;
    private String status;
    private LocalDateTime createdAt;

    public ApprovalRequest(int approvalId, int reservationId,
                           String status, LocalDateTime createdAt) {
        this.approvalId = approvalId;
        this.reservationId = reservationId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getApprovalId() {
        return approvalId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

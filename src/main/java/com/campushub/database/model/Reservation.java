
package com.campushub.database.model;

import java.time.LocalDateTime;

public class Reservation {

    private int reservationId;
    private int userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    private String status;

    public Reservation(int reservationId, int userId,
                       LocalDateTime startTime, LocalDateTime endTime,
                       String purpose, String status) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.status = status;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getStatus() {
        return status;
    }
}

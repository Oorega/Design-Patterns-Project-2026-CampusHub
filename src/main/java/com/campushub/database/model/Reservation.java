package com.campushub.database.model;

import com.campushub.reservation.states.*;
import java.time.LocalDateTime;

public class Reservation {

    private int reservationId;
    private int userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    
    private ReservationState currentState;

    public Reservation(int reservationId, int userId,
                       LocalDateTime startTime, LocalDateTime endTime,
                       String purpose, String status) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.setStateFromString(status); 
    }

    
    public Reservation(int userId, LocalDateTime startTime, LocalDateTime endTime, String purpose) {
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.currentState = new PendingState(); 
    }

   

    public void setState(ReservationState state) {
        this.currentState = state;
    }

    public ReservationState getCurrentState() {
        return currentState;
    }

    public void approve() { currentState.approve(this); }
    public void reject() { currentState.reject(this); }
    public void checkIn() { currentState.checkIn(this); }
    public void cancel() { currentState.cancel(this); }
    
    public String getStatus() {
        return currentState.getStatusName();
    }

    private void setStateFromString(String status) {
        if (status == null) {
            this.currentState = new PendingState();
            return;
        }
        switch (status.toUpperCase()) {
            case "PENDING" -> this.currentState = new PendingState();
            case "APPROVED" -> this.currentState = new ApprovedState();
            case "CHECKED_IN" -> this.currentState = new CheckedInState();
            case "CANCELLED" -> this.currentState = new CancelledState();
            case "REJECTED" -> this.currentState = new RejectedState();
            default -> this.currentState = new PendingState();
        }
    }

   

    public int getReservationId() {
        return reservationId;
    }
    
    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
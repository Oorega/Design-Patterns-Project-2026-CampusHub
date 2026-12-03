package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public class PendingState implements ReservationState {
    @Override
    public void approve(Reservation reservation) {
        System.out.println("Reservation approved.");
        reservation.setState(new ApprovedState());
    }

    @Override
    public void reject(Reservation reservation) {
        System.out.println("Reservation rejected.");
        reservation.setState(new RejectedState());
    }

    @Override
    public void checkIn(Reservation reservation) {
        System.out.println("Cannot check-in. Approval is still pending.");
    }

    @Override
    public void cancel(Reservation reservation) {
        System.out.println("Reservation cancelled by user.");
        reservation.setState(new CancelledState());
    }

    @Override
    public String getStatusName() { return "PENDING"; }
}
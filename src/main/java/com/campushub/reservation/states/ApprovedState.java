package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public class ApprovedState implements ReservationState {
    @Override
    public void approve(Reservation reservation) {
        System.out.println("Reservation is already approved.");
    }

    @Override
    public void reject(Reservation reservation) {
        System.out.println("Cannot reject an already approved reservation. Cancel it instead.");
    }

    @Override
    public void checkIn(Reservation reservation) {
        System.out.println("Checked in successfully.");
        reservation.setState(new CheckedInState());
    }

    @Override
    public void cancel(Reservation reservation) {
        System.out.println("Approved reservation cancelled.");
        reservation.setState(new CancelledState());
    }

    @Override
    public String getStatusName() { return "APPROVED"; }
}
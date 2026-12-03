package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public class CheckedInState implements ReservationState {
    @Override
    public void approve(Reservation reservation) {
        System.out.println("Already checked in.");
    }

    @Override
    public void reject(Reservation reservation) {
        System.out.println("Cannot reject an active check-in.");
    }

    @Override
    public void checkIn(Reservation reservation) {
        System.out.println("Already checked in.");
    }

    @Override
    public void cancel(Reservation reservation) {
        System.out.println("Checked-in reservation cancelled.");
        reservation.setState(new CancelledState());
    }

    @Override
    public String getStatusName() { return "CHECKED_IN"; }
}
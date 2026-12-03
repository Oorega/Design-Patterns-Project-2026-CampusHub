package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public class CancelledState implements ReservationState {
    @Override
    public void approve(Reservation reservation) {
        System.out.println("Cannot approve a cancelled reservation.");
    }

    @Override
    public void reject(Reservation reservation) {
        System.out.println("Cannot reject a cancelled reservation.");
    }

    @Override
    public void checkIn(Reservation reservation) {
        System.out.println("Cannot check-in a cancelled reservation.");
    }

    @Override
    public void cancel(Reservation reservation) {
        System.out.println("Reservation is already cancelled.");
    }

    @Override
    public String getStatusName() { return "CANCELLED"; }
}
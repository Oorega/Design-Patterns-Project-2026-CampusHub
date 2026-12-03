package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public class RejectedState implements ReservationState {
    @Override
    public void approve(Reservation reservation) {
        System.out.println("Cannot approve a rejected reservation.");
    }

    @Override
    public void reject(Reservation reservation) {
        System.out.println("Already rejected.");
    }

    @Override
    public void checkIn(Reservation reservation) {
        System.out.println("Cannot check-in a rejected reservation.");
    }

    @Override
    public void cancel(Reservation reservation) {
        System.out.println("Rejected reservation cannot be cancelled.");
    }

    @Override
    public String getStatusName() { return "REJECTED"; }
}
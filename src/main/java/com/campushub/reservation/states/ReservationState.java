package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;

public interface ReservationState {
    void approve(Reservation reservation);
    void reject(Reservation reservation);
    void checkIn(Reservation reservation);
    void cancel(Reservation reservation);
    String getStatusName();
}
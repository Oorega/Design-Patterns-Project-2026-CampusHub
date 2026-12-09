package com.campushub.access;

import com.campushub.database.model.User;
import com.campushub.services.ReservationService;

import java.time.LocalDateTime;

public class RealReservationBooking implements ReservationBooking {

    private final ReservationService reservationService;

    public RealReservationBooking(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public boolean book(User user, int resourceId, LocalDateTime start, LocalDateTime end, String purpose) {
        return reservationService.makeReservation(user.getUserId(), resourceId, start, end, purpose);
    }
}

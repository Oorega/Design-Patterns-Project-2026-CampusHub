package com.campushub.waitlist;

import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.model.Reservation;

import java.sql.SQLException;

public class WaitlistPromotionObserver implements ReservationObserver {
    private final WaitlistService waitlistService;
    private final ReservationDAO reservationDAO;

    public WaitlistPromotionObserver(WaitlistService waitlistService, ReservationDAO reservationDAO) {
        this.waitlistService = waitlistService;
        this.reservationDAO = reservationDAO;
    }

    @Override
    public void onEvent(ReservationEvent event) {
        if (event.getType() != EventType.SLOT_RELEASED) return;
        try {
            Reservation res = reservationDAO.getReservationById(event.getReservationId());
            if (res == null) return;
            waitlistService.offerNext(event.getResourceId(), res.getStartTime(), res.getEndTime());
        } catch (SQLException e) {
            System.err.println("Waitlist promotion failed: " + e.getMessage());
        }
    }
}
package com.campushub.waitlist;

import com.campushub.database.dao.CheckInDAO;
import com.campushub.database.dao.ReservationResourceDAO;
import com.campushub.database.model.Reservation;
import com.campushub.services.ReservationService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class CheckInService {

    private static final int EARLY_MINUTES = 10;
    private static final int GRACE_MINUTES = 15;

    private final CheckInDAO checkInDAO = new CheckInDAO();
    private final ReservationResourceDAO reservationResourceDAO = new ReservationResourceDAO();
    private final ReservationService reservationService;
    private final ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();

    public CheckInService(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public boolean checkIn(Reservation res) throws SQLException {
        if (!"APPROVED".equals(res.getStatus())) return false;
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(res.getStartTime().minusMinutes(EARLY_MINUTES))) return false;
        if (now.isAfter(res.getStartTime().plusMinutes(GRACE_MINUTES))) return false;

        ensureRecord(res.getReservationId());
        if (!checkInDAO.checkIn(res.getReservationId())) return false;
        return reservationService.checkInReservation(res);
    }

    public boolean processNoShow(Reservation res) throws SQLException {
        if (!"APPROVED".equals(res.getStatus())) return false;
        if (LocalDateTime.now().isBefore(res.getStartTime().plusMinutes(GRACE_MINUTES))) return false;

        ensureRecord(res.getReservationId());
        if (!checkInDAO.markNoShow(res.getReservationId())) return false;

        int resourceId = reservationResourceDAO.getResourcesByReservation(res.getReservationId())
                .get(0).getResourceId();
        reservationService.cancelReservation(res);

        publisher.publish(new ReservationEvent(EventType.NO_SHOW, res.getReservationId(),
                resourceId, res.getUserId(), "You did not check in. Your reservation was released."));
        publisher.publish(new ReservationEvent(EventType.SLOT_RELEASED, res.getReservationId(),
                resourceId, res.getUserId(), "Slot released."));
        return true;
    }

    public int processNoShows(List<Reservation> reservations) throws SQLException {
        int count = 0;
        for (Reservation r : reservations) {
            if (processNoShow(r)) count++;
        }
        return count;
    }

    private void ensureRecord(int reservationId) throws SQLException {
        if (checkInDAO.getCheckInByReservation(reservationId) == null) {
            checkInDAO.createCheckInRecord(reservationId);
        }
    }
}
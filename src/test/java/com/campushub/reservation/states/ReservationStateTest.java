
package com.campushub.reservation.states;

import com.campushub.database.model.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationStateTest {

    private Reservation createReservation(String status) {
        return new Reservation(
                1,
                1,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 11, 0),
                "State test",
                status
        );
    }

    @Test
    void pending_CanBeApproved() {
        Reservation r = createReservation("PENDING");

        r.approve();

        assertEquals("APPROVED", r.getStatus());
    }

    @Test
    void pending_CanBeRejected() {
        Reservation r = createReservation("PENDING");

        r.reject();

        assertEquals("REJECTED", r.getStatus());
    }

    @Test
    void pending_CanBeCancelled() {
        Reservation r = createReservation("PENDING");

        r.cancel();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void pending_CannotCheckIn() {
        Reservation r = createReservation("PENDING");

        r.checkIn();

        assertEquals("PENDING", r.getStatus());
    }

    @Test
    void approved_CanCheckIn() {
        Reservation r = createReservation("APPROVED");

        r.checkIn();

        assertEquals("CHECKED_IN", r.getStatus());
    }

    @Test
    void approved_CanBeCancelled() {
        Reservation r = createReservation("APPROVED");

        r.cancel();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void approved_CannotBeRejected() {
        Reservation r = createReservation("APPROVED");

        r.reject();

        assertEquals("APPROVED", r.getStatus());
    }

    @Test
    void approved_CannotBeApprovedAgain() {
        Reservation r = createReservation("APPROVED");

        r.approve();

        assertEquals("APPROVED", r.getStatus());
    }

    @Test
    void rejected_CannotBeApproved() {
        Reservation r = createReservation("REJECTED");

        r.approve();

        assertEquals("REJECTED", r.getStatus());
    }

    @Test
    void rejected_CannotBeCancelled() {
        Reservation r = createReservation("REJECTED");

        r.cancel();

        assertEquals("REJECTED", r.getStatus());
    }

    @Test
    void rejected_CannotCheckIn() {
        Reservation r = createReservation("REJECTED");

        r.checkIn();

        assertEquals("REJECTED", r.getStatus());
    }

    @Test
    void rejected_CannotBeRejectedAgain() {
        Reservation r = createReservation("REJECTED");

        r.reject();

        assertEquals("REJECTED", r.getStatus());
    }

    @Test
    void cancelled_CannotBeApproved() {
        Reservation r = createReservation("CANCELLED");

        r.approve();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void cancelled_CannotBeRejected() {
        Reservation r = createReservation("CANCELLED");

        r.reject();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void cancelled_CannotCheckIn() {
        Reservation r = createReservation("CANCELLED");

        r.checkIn();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void cancelled_CannotBeCancelledAgain() {
        Reservation r = createReservation("CANCELLED");

        r.cancel();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void checkedIn_CanBeCancelled() {
        Reservation r = createReservation("CHECKED_IN");

        r.cancel();

        assertEquals("CANCELLED", r.getStatus());
    }

    @Test
    void checkedIn_CannotBeApproved() {
        Reservation r = createReservation("CHECKED_IN");

        r.approve();

        assertEquals("CHECKED_IN", r.getStatus());
    }

    @Test
    void checkedIn_CannotBeRejected() {
        Reservation r = createReservation("CHECKED_IN");

        r.reject();

        assertEquals("CHECKED_IN", r.getStatus());
    }

    @Test
    void checkedIn_CannotCheckInAgain() {
        Reservation r = createReservation("CHECKED_IN");

        r.checkIn();

        assertEquals("CHECKED_IN", r.getStatus());
    }

    @Test
    void nullStatusDefaultsToPending() {
        Reservation r = createReservation(null);

        assertEquals("PENDING", r.getStatus());
    }
}


package com.campushub.reservation.strategies;

import com.campushub.database.model.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConflictCheckStrategyTest {

    private final StandardConflictStrategy standard =
            new StandardConflictStrategy();

    private final LabBufferConflictStrategy labBuffer =
            new LabBufferConflictStrategy();

    private final LocalDateTime start =
            LocalDateTime.of(2026, 12, 15, 10, 0);

    private Reservation createReservation(
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status) {

        return new Reservation(
                1,
                1,
                startTime,
                endTime,
                "Test reservation",
                status
        );
    }

    // Standard Strategy Tests

    @Test
    void standard_NoExistingReservations_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        assertFalse(standard.hasConflict(newRes, List.of()));
    }

    @Test
    void standard_OverlappingReservations_HasConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(30),
                start.plusMinutes(90),
                "APPROVED");

        assertTrue(standard.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void standard_CancelledReservation_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(30),
                start.plusMinutes(90),
                "CANCELLED");

        assertFalse(standard.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void standard_RejectedReservation_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(30),
                start.plusMinutes(90),
                "REJECTED");

        assertFalse(standard.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void standard_TenMinuteGap_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(70),
                start.plusMinutes(130),
                "APPROVED");

        assertFalse(standard.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void standard_FifteenMinuteGap_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(75),
                start.plusMinutes(135),
                "APPROVED");

        assertFalse(standard.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void standard_ConsecutiveReservations_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusHours(1),
                start.plusHours(2),
                "APPROVED");

        assertFalse(standard.hasConflict(newRes, List.of(existing)));
    }

    // Lab Buffer Strategy Tests

    @Test
    void labBuffer_NoExistingReservations_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        assertFalse(labBuffer.hasConflict(newRes, List.of()));
    }

    @Test
    void labBuffer_OverlappingReservations_HasConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(30),
                start.plusMinutes(90),
                "APPROVED");

        assertTrue(labBuffer.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void labBuffer_CancelledReservation_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(65),
                start.plusMinutes(125),
                "CANCELLED");

        assertFalse(labBuffer.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void labBuffer_RejectedReservation_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(65),
                start.plusMinutes(125),
                "REJECTED");

        assertFalse(labBuffer.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void labBuffer_TenMinuteGap_HasConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(70),
                start.plusMinutes(130),
                "APPROVED");

        assertTrue(labBuffer.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void labBuffer_FifteenMinuteGap_NoConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusMinutes(75),
                start.plusMinutes(135),
                "APPROVED");

        assertFalse(labBuffer.hasConflict(newRes, List.of(existing)));
    }

    @Test
    void labBuffer_ConsecutiveReservations_HasConflict() {
        Reservation newRes = createReservation(
                start, start.plusHours(1), "PENDING");

        Reservation existing = createReservation(
                start.plusHours(1),
                start.plusHours(2),
                "APPROVED");

        assertTrue(labBuffer.hasConflict(newRes, List.of(existing)));
    }
}

package com.campushub.presentation.viewmodel;

import com.campushub.presentation.util.Formats;

import java.time.LocalDate;
import java.time.LocalTime;

/** UI-only view model of a reservation. The Reservations module will provide the real entity. */
public record ReservationItem(
        String id,
        String userId,
        String requesterName,
        String resourceId,
        String resourceName,
        ResourceType resourceType,
        LocalDate date,
        LocalTime start,
        LocalTime end,
        String purpose,
        int attendees,
        String notes,
        ReservationStatus status,
        LocalTime checkInTime,
        boolean noShow,
        String approverNote) {

    public String timeRange() {
        return Formats.range(start, end);
    }

    public boolean isCheckedIn() {
        return checkInTime != null;
    }

    public boolean isPast() {
        return date.isBefore(LocalDate.now());
    }

    public ReservationItem withStatus(ReservationStatus newStatus) {
        return new ReservationItem(id, userId, requesterName, resourceId, resourceName, resourceType, date, start, end,
                purpose, attendees, notes, newStatus, checkInTime, noShow, approverNote);
    }

    public ReservationItem withStatus(ReservationStatus newStatus, String note) {
        return new ReservationItem(id, userId, requesterName, resourceId, resourceName, resourceType, date, start, end,
                purpose, attendees, notes, newStatus, checkInTime, noShow, note);
    }

    public ReservationItem withCheckIn(LocalTime time) {
        return new ReservationItem(id, userId, requesterName, resourceId, resourceName, resourceType, date, start, end,
                purpose, attendees, notes, status, time, false, approverNote);
    }

    public ReservationItem withNoShow() {
        return new ReservationItem(id, userId, requesterName, resourceId, resourceName, resourceType, date, start, end,
                purpose, attendees, notes, ReservationStatus.EXPIRED, null, true, approverNote);
    }

    public ReservationItem withSchedule(LocalDate newDate, LocalTime newStart, LocalTime newEnd, String newPurpose) {
        return new ReservationItem(id, userId, requesterName, resourceId, resourceName, resourceType, newDate,
                newStart, newEnd, newPurpose, attendees, notes, status, checkInTime, noShow, approverNote);
    }
}
